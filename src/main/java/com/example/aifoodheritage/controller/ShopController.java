package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.shop.ShopQueryDTO;
import com.example.aifoodheritage.dto.shop.ShopSaveDTO;
import com.example.aifoodheritage.service.FoodShopService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.shop.FoodShopDetailVO;
import com.example.aifoodheritage.vo.shop.FoodShopVO;
import com.example.aifoodheritage.vo.shop.ShopMapPointVO;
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
@RequestMapping("/api/shop")
public class ShopController {

    private final FoodShopService foodShopService;

    public ShopController(FoodShopService foodShopService) {
        this.foodShopService = foodShopService;
    }

    @GetMapping("/list")
    public ApiResponse<PageResult<FoodShopVO>> list(ShopQueryDTO dto) {
        return ApiResponse.success(foodShopService.pageList(dto));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<FoodShopDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(foodShopService.detail(id));
    }

    @GetMapping("/map-points")
    public ApiResponse<List<ShopMapPointVO>> mapPoints() {
        return ApiResponse.success(foodShopService.mapPoints());
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@Valid @RequestBody ShopSaveDTO dto) {
        AuthUtils.requireAdmin();
        foodShopService.save(dto);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtils.requireAdmin();
        foodShopService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
