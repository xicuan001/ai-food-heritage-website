package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.dto.comment.ShopCommentSaveDTO;
import com.example.aifoodheritage.service.ShopCommentService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.shop.ShopCommentVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final ShopCommentService shopCommentService;

    public CommentController(ShopCommentService shopCommentService) {
        this.shopCommentService = shopCommentService;
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@Valid @RequestBody ShopCommentSaveDTO dto) {
        AuthUtils.requireLogin();
        shopCommentService.addComment(dto);
        return ApiResponse.success("评论成功", null);
    }

    @GetMapping("/list/{shopId}")
    public ApiResponse<List<ShopCommentVO>> list(@PathVariable Long shopId) {
        return ApiResponse.success(shopCommentService.listByShopId(shopId));
    }

    @GetMapping("/admin/list")
    public ApiResponse<List<ShopCommentVO>> listAll() {
        AuthUtils.requireAdmin();
        return ApiResponse.success(shopCommentService.listAll());
    }

    @DeleteMapping("/admin/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtils.requireAdmin();
        shopCommentService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
