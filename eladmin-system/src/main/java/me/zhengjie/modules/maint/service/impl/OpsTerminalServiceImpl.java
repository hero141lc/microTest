/*
 *  Copyright 2019-2025 Zheng Jie
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.modules.maint.service.impl;

import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.maint.service.OpsTerminalService;
import me.zhengjie.modules.maint.service.dto.OpsCommandRequest;
import me.zhengjie.modules.maint.service.dto.OpsCommandResult;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;
import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * 运维终端服务实现（白名单命令）
 *
 * 只实现安全运维查询和固定动作，不执行任意系统命令。
 *
 * @author Aurora
 * @date 2025-12-17
 */
@Service
@RequiredArgsConstructor
public class OpsTerminalServiceImpl implements OpsTerminalService {

    /**
     * 固定的可 ping 地址，仅用于内网连通性测试
     */
    @Value("${ops.terminal.ping-host:127.0.0.1}")
    private String pingHost;

    /**
     * 应用日志文件路径，用于 tail-app-log 命令
     */
    @Value("${ops.terminal.app-log-path:logs/app.log}")
    private String appLogPath;

    /**
     * 终端当前工作目录（受限在应用根目录之内）
     */
    private File rootDir;

    private File currentDir;

    @PostConstruct
    public void initWorkDir() {
        File root = new File(System.getProperty("user.dir"));
        try {
            this.rootDir = root.getCanonicalFile();
        } catch (IOException e) {
            this.rootDir = root;
        }
        this.currentDir = this.rootDir;
    }

    @Override
    public OpsCommandResult execute(OpsCommandRequest request) {
        OpsCommandResult result = new OpsCommandResult();
        if (request == null || StringUtils.isBlank(request.getCommand())) {
            result.setCommand(null);
            result.setSuccess(false);
            result.setMessage("命令不能为空");
            result.getOutputLines().add("可用命令：help");
            return result;
        }
        String raw = request.getCommand().trim();
        // 拆分命令与参数，命令名统一转小写，参数保持原样
        String[] parts = raw.split("\\s+");
        String cmd = parts[0].toLowerCase();
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);
        result.setCommand(raw);

        switch (cmd) {
            case "help":
                handleHelp(result);
                break;
            case "sysinfo":
                handleSysInfo(result);
                break;
            case "jvm":
                handleJvm(result);
                break;
            case "disk":
                handleDisk(result);
                break;
            case "pwd":
                handlePwd(result);
                break;
            case "ls":
                handleLs(result);
                break;
            case "cd":
                handleCd(args, result);
                break;
            case "tail-app-log":
                handleTailAppLog(result);
                break;
            case "ping-fixed":
                handlePingFixed(result);
                break;
            case "run-backup":
                handleRunBackup(result);
                break;
            default:
                result.setSuccess(false);
                result.setMessage("未知命令：" + cmd);
                result.getOutputLines().add("未知命令：" + cmd);
                result.getOutputLines().add("输入 help 查看支持的命令列表。");
                break;
        }
        return result;
    }

    private void handleHelp(OpsCommandResult result) {
        result.setSuccess(true);
        result.setMessage("支持的运维命令列表");
        List<String> lines = result.getOutputLines();
        lines.add("支持的命令：");
        lines.add("  help          - 查看帮助与命令列表");
        lines.add("  pwd           - 查看当前工作目录");
        lines.add("  ls            - 列出当前工作目录下的文件和子目录");
        lines.add("  cd <dir>      - 切换当前工作目录（限制在应用根目录之内）");
        lines.add("  sysinfo       - 查看系统基础信息与运行时长");
        lines.add("  jvm           - 查看 JVM 内存与启动参数信息");
        lines.add("  disk          - 查看磁盘空间使用情况（当前工作目录所在盘）");
        lines.add("  tail-app-log  - 查看应用日志文件最后若干行（配置项 ops.terminal.app-log-path）");
        lines.add("  ping-fixed    - 测试到固定主机的连通性（配置项 ops.terminal.ping-host）");
        lines.add("  run-backup    - 执行预置备份动作（示例：仅输出模拟信息，可按需在代码中接具体业务）");
    }

    private void handleSysInfo(OpsCommandResult result) {
        Runtime runtime = Runtime.getRuntime();
        int cpuCores = runtime.availableProcessors();

        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        long uptimeMs = runtimeMXBean.getUptime();
        Duration uptime = Duration.ofMillis(uptimeMs);
        // Java 8 兼容写法：手动拆分为天/时/分/秒（Java 9 才有 toDaysPart 等方法）
        long totalSeconds = uptime.getSeconds();
        long days = totalSeconds / (24 * 60 * 60);
        long hours = (totalSeconds % (24 * 60 * 60)) / (60 * 60);
        long minutes = (totalSeconds % (60 * 60)) / 60;
        long seconds = totalSeconds % 60;

        result.setSuccess(true);
        result.setMessage("系统信息");
        List<String> lines = result.getOutputLines();
        lines.add("操作系统: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        lines.add("架构: " + System.getProperty("os.arch"));
        lines.add("CPU 核心数: " + cpuCores);
        lines.add("Java 版本: " + System.getProperty("java.version"));
        lines.add("用户: " + System.getProperty("user.name"));
        lines.add("工作目录: " + System.getProperty("user.dir"));
        lines.add(String.format("应用已运行: %d天 %d小时 %d分钟 %d秒", days, hours, minutes, seconds));
    }

    private void handleJvm(OpsCommandResult result) {
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = memoryMXBean.getHeapMemoryUsage();
        MemoryUsage nonHeap = memoryMXBean.getNonHeapMemoryUsage();
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();

        result.setSuccess(true);
        result.setMessage("JVM 信息");
        List<String> lines = result.getOutputLines();
        lines.add("JVM 名称: " + runtimeMXBean.getVmName());
        lines.add("JVM 版本: " + runtimeMXBean.getVmVersion());
        lines.add("JVM 供应商: " + runtimeMXBean.getVmVendor());
        lines.add("启动参数: " + String.join(" ", runtimeMXBean.getInputArguments()));
        lines.add("");
        lines.add("堆内存（Heap）：");
        lines.add(String.format("  初始: %d MB", heap.getInit() / 1024 / 1024));
        lines.add(String.format("  已用: %d MB", heap.getUsed() / 1024 / 1024));
        lines.add(String.format("  最大: %d MB", heap.getMax() / 1024 / 1024));
        lines.add("");
        lines.add("非堆内存（Non-Heap）：");
        lines.add(String.format("  初始: %d MB", nonHeap.getInit() / 1024 / 1024));
        lines.add(String.format("  已用: %d MB", nonHeap.getUsed() / 1024 / 1024));
        lines.add(String.format("  最大: %d MB", nonHeap.getMax() / 1024 / 1024));
    }

    private void handleDisk(OpsCommandResult result) {
        File store = currentDir != null ? currentDir : new File(System.getProperty("user.dir"));
        long total = store.getTotalSpace();
        long free = store.getUsableSpace();
        long used = total - free;

        result.setSuccess(true);
        result.setMessage("磁盘信息（当前工作目录所在盘）");
        List<String> lines = result.getOutputLines();
        lines.add("路径: " + store.getAbsolutePath());
        lines.add(String.format("总空间: %s", FileUtil.getSize(total)));
        lines.add(String.format("已使用: %s", FileUtil.getSize(used)));
        lines.add(String.format("可用: %s", FileUtil.getSize(free)));
    }

    /**
     * pwd：显示当前工作目录
     */
    private void handlePwd(OpsCommandResult result) {
        File dir = currentDir != null ? currentDir : rootDir;
        if (dir == null) {
            dir = new File(System.getProperty("user.dir"));
        }
        result.setSuccess(true);
        result.setMessage("当前工作目录");
        result.getOutputLines().add(dir.getAbsolutePath());
    }

    /**
     * ls：列出当前工作目录内容
     */
    private void handleLs(OpsCommandResult result) {
        File dir = currentDir != null ? currentDir : rootDir;
        if (dir == null) {
            dir = new File(System.getProperty("user.dir"));
        }
        if (!dir.exists() || !dir.isDirectory()) {
            result.setSuccess(false);
            result.setMessage("当前工作目录不存在或不是目录: " + dir.getPath());
            result.getOutputLines().add(result.getMessage());
            return;
        }
        File[] files = dir.listFiles();
        result.setSuccess(true);
        result.setMessage("目录列表: " + dir.getAbsolutePath());
        if (files == null || files.length == 0) {
            result.getOutputLines().add("(空目录)");
            return;
        }
        for (File f : files) {
            String name = f.getName();
            if (f.isDirectory()) {
                result.getOutputLines().add("[DIR] " + name);
            } else {
                result.getOutputLines().add("      " + name + " (" + FileUtil.getSize(f.length()) + ")");
            }
        }
    }

    /**
     * cd：切换当前工作目录（限制在应用根目录之内）
     */
    private void handleCd(String[] args, OpsCommandResult result) {
        if (args == null || args.length == 0) {
            result.setSuccess(false);
            result.setMessage("用法：cd <目录>");
            result.getOutputLines().add("用法：cd <目录>");
            return;
        }
        String targetPath = args[0];
        File base = currentDir != null ? currentDir : rootDir;
        if (base == null) {
            base = new File(System.getProperty("user.dir"));
        }
        File target = new File(targetPath);
        if (!target.isAbsolute()) {
            target = new File(base, targetPath);
        }
        try {
            File canonicalTarget = target.getCanonicalFile();
            // 安全限制：必须在 rootDir 之内
            File root = rootDir != null ? rootDir : base;
            if (root != null) {
                String rootPath = root.getCanonicalPath();
                String targetCanonicalPath = canonicalTarget.getCanonicalPath();
                if (!targetCanonicalPath.startsWith(rootPath)) {
                    result.setSuccess(false);
                    result.setMessage("禁止切换到应用根目录之外的路径");
                    result.getOutputLines().add(result.getMessage());
                    return;
                }
            }
            if (!canonicalTarget.exists() || !canonicalTarget.isDirectory()) {
                result.setSuccess(false);
                result.setMessage("目录不存在或不是目录: " + canonicalTarget.getPath());
                result.getOutputLines().add(result.getMessage());
                return;
            }
            this.currentDir = canonicalTarget;
            result.setSuccess(true);
            result.setMessage("已切换目录");
            result.getOutputLines().add("当前工作目录: " + canonicalTarget.getAbsolutePath());
        } catch (IOException e) {
            result.setSuccess(false);
            result.setMessage("切换目录失败: " + e.getMessage());
            result.getOutputLines().add(result.getMessage());
        }
    }

    private void handleTailAppLog(OpsCommandResult result) {
        File logFile = new File(appLogPath);
        if (!logFile.exists() || !logFile.isFile()) {
            result.setSuccess(false);
            result.setMessage("日志文件不存在: " + logFile.getPath());
            result.getOutputLines().add("日志文件不存在: " + logFile.getPath());
            return;
        }

        // 读取最后若干行，使用 Hutool 提供的 UTF-8 工具方法
        List<String> allLines = FileUtil.readUtf8Lines(logFile);
        Deque<String> deque = new ArrayDeque<>();
        for (String line : allLines) {
            deque.addLast(line);
            if (deque.size() > 100) {
                deque.removeFirst();
            }
        }

        result.setSuccess(true);
        result.setMessage("应用日志最后 100 行（路径: " + logFile.getPath() + "）");
        result.getOutputLines().addAll(deque);
    }

    private void handlePingFixed(OpsCommandResult result) {
        try {
            InetAddress address = InetAddress.getByName(pingHost);
            Instant start = Instant.now();
            boolean reachable = address.isReachable(3000);
            Instant end = Instant.now();
            long millis = Duration.between(start, end).toMillis();

            result.setSuccess(true);
            result.setMessage("Ping 结果");
            List<String> lines = result.getOutputLines();
            lines.add("目标主机: " + pingHost + " (" + address.getHostAddress() + ")");
            lines.add("可达: " + reachable);
            lines.add("耗时: " + millis + " ms");
        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Ping 失败: " + e.getMessage());
            result.getOutputLines().add("Ping 失败: " + e.getMessage());
        }
    }

    private void handleRunBackup(OpsCommandResult result) {
        // 这里仅做示例：实际项目中你可以在此处调用安全的备份服务、任务队列等
        result.setSuccess(true);
        result.setMessage("已触发预置备份任务（示例）");
        List<String> lines = result.getOutputLines();
        lines.add("已触发预置备份任务（示例输出）。");
        lines.add("你可以在 OpsTerminalServiceImpl#handleRunBackup 中接入真实的备份逻辑。");
    }
}


