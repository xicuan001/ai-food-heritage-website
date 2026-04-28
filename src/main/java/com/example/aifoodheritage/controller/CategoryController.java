package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.dto.category.CategorySaveDTO;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.service.CategoryService;
import com.example.aifoodheritage.util.AuthUtils;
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
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public ApiResponse<List<FoodCategory>> list() {
        return ApiResponse.success(categoryService.listAll());
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@Valid @RequestBody CategorySaveDTO dto) {
        AuthUtils.requireAdmin();
        categoryService.save(dto);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtils.requireAdmin();
        categoryService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
