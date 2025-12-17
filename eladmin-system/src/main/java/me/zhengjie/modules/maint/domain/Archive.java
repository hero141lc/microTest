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
package me.zhengjie.modules.maint.domain;

import io.swagger.annotations.ApiModelProperty;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.Getter;
import lombok.Setter;
import me.zhengjie.base.BaseEntity;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/**
* @author zhanghouying
* @date 2025-12-17
*/
@Entity
@Getter
@Setter
@Table(name="mnt_archive")
public class Archive extends BaseEntity implements Serializable {

    @Id
    @Column(name = "archive_id")
    @ApiModelProperty(value = "ID", hidden = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty(value = "档案名称")
    private String name;

    @ApiModelProperty(value = "压缩包路径")
    private String filePath;

    @ApiModelProperty(value = "档案大小(字节)")
    private Long size;

    @ApiModelProperty(value = "文件类型")
    private String fileType;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ManyToOne
    @JoinColumn(name = "server_id")
    @ApiModelProperty(value = "所属服务器")
    private ServerDeploy server;

    public void copy(Archive source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Archive archive = (Archive) o;
        return Objects.equals(id, archive.id) &&
                Objects.equals(name, archive.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}