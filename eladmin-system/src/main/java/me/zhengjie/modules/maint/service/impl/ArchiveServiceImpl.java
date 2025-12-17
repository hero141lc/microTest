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
import me.zhengjie.config.properties.FileProperties;
import me.zhengjie.modules.maint.domain.Archive;
import me.zhengjie.modules.maint.domain.ServerDeploy;
import me.zhengjie.modules.maint.repository.ArchiveRepository;
import me.zhengjie.modules.maint.repository.ServerDeployRepository;
import me.zhengjie.modules.maint.service.ArchiveService;
import me.zhengjie.modules.maint.service.dto.ArchiveDto;
import me.zhengjie.modules.maint.service.dto.ArchiveQueryCriteria;
import me.zhengjie.modules.maint.service.mapstruct.ArchiveMapper;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageResult;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
* @author zhanghouying
* @date 2025-12-17
*/
@Service
@RequiredArgsConstructor
public class ArchiveServiceImpl implements ArchiveService {

    private final ArchiveRepository archiveRepository;
    private final ArchiveMapper archiveMapper;
    private final FileProperties fileProperties;
    private final ServerDeployRepository serverDeployRepository;

    @Override
    public PageResult<ArchiveDto> queryAll(ArchiveQueryCriteria criteria, Pageable pageable){
        Page<Archive> page = archiveRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(archiveMapper::toDto));
    }

    @Override
    public List<ArchiveDto> queryAll(ArchiveQueryCriteria criteria){
        return archiveMapper.toDto(archiveRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    public ArchiveDto findById(Long id) {
        Archive archive = archiveRepository.findById(id).orElseGet(Archive::new);
        ValidationUtil.isNull(archive.getId(),"Archive","id",id);
        return archiveMapper.toDto(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArchiveDto upload(MultipartFile file, Long serverId, String remark) {
        // 验证服务器是否存在
        ServerDeploy serverDeploy = serverDeployRepository.findById(serverId).orElse(null);
        ValidationUtil.isNull(serverDeploy,"ServerDeploy","id",serverId);
        
        // 上传文件
        String filePath = fileProperties.getPath().getPath();
        File uploadedFile = FileUtil.upload(file, filePath);
        ValidationUtil.isNull(uploadedFile, "Archive", "file", file.getOriginalFilename());
        
        // 创建档案实体
        Archive archive = new Archive();
        archive.setName(FileUtil.getFileNameNoEx(file.getOriginalFilename()));
        archive.setFilePath(uploadedFile.getAbsolutePath());
        archive.setSize(file.getSize());
        archive.setFileType(FileUtil.getExtensionName(file.getOriginalFilename()));
        archive.setRemark(remark);
        archive.setServer(serverDeploy);
        
        // 保存到数据库
        archiveRepository.save(archive);
        
        return archiveMapper.toDto(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Archive resources) {
        Archive archive = archiveRepository.findById(resources.getId()).orElseGet(Archive::new);
        ValidationUtil.isNull( archive.getId(),"Archive","id",resources.getId());
        archive.copy(resources);
        archiveRepository.save(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Set<Long> ids) {
        for (Long id : ids) {
            Archive archive = archiveRepository.findById(id).orElseGet(Archive::new);
            if(archive.getId() != null) {
                // 删除物理文件
                File file = new File(archive.getFilePath());
                if(file.exists()) {
                    file.delete();
                }
                // 删除数据库记录
                archiveRepository.deleteById(id);
            }
        }
    }

    @Override
    public void download(List<ArchiveDto> archiveDtos, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ArchiveDto archiveDto : archiveDtos) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("档案名称", archiveDto.getName());
            map.put("文件路径", archiveDto.getFilePath());
            map.put("档案大小", FileUtil.getSize(archiveDto.getSize()));
            map.put("文件类型", archiveDto.getFileType());
            map.put("所属服务器", archiveDto.getServer() != null ? archiveDto.getServer().getName() : "");
            map.put("备注", archiveDto.getRemark());
            map.put("创建时间", archiveDto.getCreateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}