package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.archive.ArchiveQueryDTO;
import com.example.aifoodheritage.dto.archive.ArchiveSaveDTO;
import com.example.aifoodheritage.service.ArchiveService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.archive.FoodArchiveDetailVO;
import com.example.aifoodheritage.vo.archive.FoodArchiveVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/archive")
public class ArchiveController {

    private final ArchiveService archiveService;

    public ArchiveController(ArchiveService archiveService) {
        this.archiveService = archiveService;
    }

    @GetMapping("/list")
    public ApiResponse<PageResult<FoodArchiveVO>> list(ArchiveQueryDTO dto) {
        return ApiResponse.success(archiveService.pageList(dto));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<FoodArchiveDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(archiveService.detail(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@Valid @RequestBody ArchiveSaveDTO dto) {
        AuthUtils.requireAdmin();
        archiveService.save(dto);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtils.requireAdmin();
        archiveService.delete(id);
        return ApiResponse.success("删除成功", null);
    }

    @PostMapping("/favorite/{archiveId}")
    public ApiResponse<Void> favorite(@PathVariable Long archiveId) {
        AuthUtils.requireLogin();
        archiveService.favorite(archiveId);
        return ApiResponse.success("收藏成功", null);
    }

    @DeleteMapping("/favorite/{archiveId}")
    public ApiResponse<Void> unfavorite(@PathVariable Long archiveId) {
        AuthUtils.requireLogin();
        archiveService.unfavorite(archiveId);
        return ApiResponse.success("取消收藏成功", null);
    }
}
