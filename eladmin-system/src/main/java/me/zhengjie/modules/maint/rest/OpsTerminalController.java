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
package me.zhengjie.modules.maint.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.maint.service.OpsTerminalService;
import me.zhengjie.modules.maint.service.dto.OpsCommandRequest;
import me.zhengjie.modules.maint.service.dto.OpsCommandResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内网运维终端接口（仅支持白名单命令）
 *
 * 说明：
 * - 仅对管理员/拥有 opsTerminal:exec 权限的用户开放；
 * - 不执行任意系统命令，只支持在服务端代码中实现的安全运维操作。
 *
 * @author Aurora
 * @date 2025-12-17
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "运维：内网终端")
@RequestMapping("/api/ops/terminal")
public class OpsTerminalController {

    private final OpsTerminalService opsTerminalService;

    @PostMapping("/exec")
    @ApiOperation("执行白名单运维命令")
    @PreAuthorize("@el.check('opsTerminal:exec')")
    public ResponseEntity<OpsCommandResult> exec(@RequestBody OpsCommandRequest request) {
        return new ResponseEntity<>(opsTerminalService.execute(request), HttpStatus.OK);
    }
}


