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
package me.zhengjie.modules.maint.service;

import me.zhengjie.modules.maint.service.dto.OpsCommandRequest;
import me.zhengjie.modules.maint.service.dto.OpsCommandResult;

/**
 * 运维终端服务（仅支持白名单命令）
 *
 * @author Aurora
 * @date 2025-12-17
 */
public interface OpsTerminalService {

    /**
     * 执行白名单运维命令
     *
     * @param request 请求
     * @return 结果
     */
    OpsCommandResult execute(OpsCommandRequest request);
}


