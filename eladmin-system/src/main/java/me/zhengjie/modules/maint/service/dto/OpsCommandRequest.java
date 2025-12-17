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
package me.zhengjie.modules.maint.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 运维终端命令请求
 *
 * @author Aurora
 * @date 2025-12-17
 */
@Getter
@Setter
public class OpsCommandRequest implements Serializable {

    @ApiModelProperty(value = "命令标识，例如：sysinfo、jvm、disk、tail-app-log、ping-fixed、run-backup")
    private String command;

    @ApiModelProperty(value = "命令参数，可选，不会直接参与系统命令拼接，仅用于安全业务逻辑")
    private String args;
}


