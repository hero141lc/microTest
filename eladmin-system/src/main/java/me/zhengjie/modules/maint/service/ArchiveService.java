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

import me.zhengjie.modules.maint.domain.Archive;
import me.zhengjie.modules.maint.service.dto.ArchiveDto;
import me.zhengjie.modules.maint.service.dto.ArchiveQueryCriteria;
import me.zhengjie.utils.PageResult;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
* @author zhanghouying
* @date 2025-12-17
*/
public interface ArchiveService {

    /**
     * 分页查询
     * @param criteria 条件
     * @param pageable 分页参数
     * @return /
     */
    PageResult<ArchiveDto> queryAll(ArchiveQueryCriteria criteria, Pageable pageable);

    /**
     * 查询全部数据
     * @param criteria 条件
     * @return /
     */
    List<ArchiveDto> queryAll(ArchiveQueryCriteria criteria);

    /**
     * 根据ID查询
     * @param id /
     * @return /
     */
    ArchiveDto findById(Long id);

    /**
     * 上传档案
     * @param file 压缩包文件
     * @param serverId 服务器ID
     * @param remark 备注
     * @return /
     */
    ArchiveDto upload(MultipartFile file, Long serverId, String remark);

    /**
     * 编辑
     * @param resources /
     */
    void update(Archive resources);

    /**
     * 删除
     * @param ids /
     */
    void delete(Set<Long> ids);

    /**
     * 导出数据
     * @param queryAll /
     * @param response /
     * @throws IOException /
     */
    void download(List<ArchiveDto> queryAll, HttpServletResponse response) throws IOException;
}