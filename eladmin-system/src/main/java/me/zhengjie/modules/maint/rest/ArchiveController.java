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
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.maint.domain.Archive;
import me.zhengjie.modules.maint.service.ArchiveService;
import me.zhengjie.modules.maint.service.dto.ArchiveDto;
import me.zhengjie.modules.maint.service.dto.ArchiveQueryCriteria;
import me.zhengjie.utils.PageResult;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
* @author zhanghouying
* @date 2025-12-17
*/
@RestController
@Api(tags = "运维：档案管理")
@RequiredArgsConstructor
@RequestMapping("/api/archive")
public class ArchiveController {

    private final ArchiveService archiveService;

    @ApiOperation("导出档案数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('archive:list')")
    public void exportArchive(HttpServletResponse response, ArchiveQueryCriteria criteria) throws IOException {
        archiveService.download(archiveService.queryAll(criteria), response);
    }

    @ApiOperation(value = "查询档案")
    @GetMapping
    @PreAuthorize("@el.check('archive:list')")
    public ResponseEntity<PageResult<ArchiveDto>> queryArchive(ArchiveQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(archiveService.queryAll(criteria, pageable), HttpStatus.OK);
    }

    @ApiOperation(value = "根据ID查询档案")
    @GetMapping(value = "/{id}")
    @PreAuthorize("@el.check('archive:list')")
    public ResponseEntity<ArchiveDto> getArchive(@PathVariable Long id){
        return new ResponseEntity<>(archiveService.findById(id), HttpStatus.OK);
    }

    @Log("上传档案")
    @ApiOperation(value = "上传档案")
    @PostMapping("/upload")
    @PreAuthorize("@el.check('archive:add')")
    public ResponseEntity<ArchiveDto> uploadArchive(@RequestParam MultipartFile file, @RequestParam Long serverId, @RequestParam(required = false) String remark){
        return new ResponseEntity<>(archiveService.upload(file, serverId, remark), HttpStatus.CREATED);
    }

    @Log("修改档案")
    @ApiOperation(value = "修改档案")
    @PutMapping
    @PreAuthorize("@el.check('archive:edit')")
    public ResponseEntity<Object> updateArchive(@Validated @RequestBody Archive resources){
        archiveService.update(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Log("删除档案")
    @ApiOperation(value = "删除档案")
    @DeleteMapping
    @PreAuthorize("@el.check('archive:del')")
    public ResponseEntity<Object> deleteArchive(@RequestBody Set<Long> ids){
        archiveService.delete(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}