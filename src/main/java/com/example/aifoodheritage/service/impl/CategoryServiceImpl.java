package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.dto.category.CategorySaveDTO;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final FoodCategoryMapper categoryMapper;

    public CategoryServiceImpl(FoodCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<FoodCategory> listAll() {
        return categoryMapper.selectList(new LambdaQueryWrapper<FoodCategory>()
                .orderByAsc(FoodCategory::getSort, FoodCategory::getId));
    }

    @Override
    public void save(CategorySaveDTO dto) {
        FoodCategory category = new FoodCategory();
        BeanUtils.copyProperties(dto, category);
        if (dto.getId() == null) {
            categoryMapper.insert(category);
            return;
        }
        if (categoryMapper.selectById(dto.getId()) == null) {
            throw new BusinessException(404, "分类不存在");
        }
        categoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        if (categoryMapper.deleteById(id) <= 0) {
            throw new BusinessException(404, "分类不存在");
        }
    }
}
