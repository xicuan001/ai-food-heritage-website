package com.example.aifoodheritage.service;

import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.shop.ShopQueryDTO;
import com.example.aifoodheritage.dto.shop.ShopSaveDTO;
import com.example.aifoodheritage.vo.shop.FoodShopDetailVO;
import com.example.aifoodheritage.vo.shop.FoodShopVO;
import com.example.aifoodheritage.vo.shop.ShopMapPointVO;

import java.util.List;

public interface FoodShopService {

    PageResult<FoodShopVO> pageList(ShopQueryDTO dto);

    FoodShopDetailVO detail(Long id);

    List<ShopMapPointVO> mapPoints();

    void save(ShopSaveDTO dto);

    void delete(Long id);
}
