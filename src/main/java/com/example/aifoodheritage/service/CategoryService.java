package com.example.aifoodheritage.service;

import com.example.aifoodheritage.dto.category.CategorySaveDTO;
import com.example.aifoodheritage.entity.FoodCategory;

import java.util.List;

public interface CategoryService {

    List<FoodCategory> listAll();

    void save(CategorySaveDTO dto);

    void delete(Long id);
}
