package com.example.aifoodheritage.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.archive.ArchiveQueryDTO;
import com.example.aifoodheritage.dto.archive.ArchiveSaveDTO;
import com.example.aifoodheritage.entity.FoodArchive;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.entity.FoodFavorite;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.FoodArchiveMapper;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.mapper.FoodFavoriteMapper;
import com.example.aifoodheritage.service.ArchiveService;
import com.example.aifoodheritage.util.UserContext;
import com.example.aifoodheritage.vo.archive.FoodArchiveDetailVO;
import com.example.aifoodheritage.vo.archive.FoodArchiveVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ArchiveServiceImpl implements ArchiveService {

    private final FoodArchiveMapper archiveMapper;

    private final FoodCategoryMapper categoryMapper;

    private final FoodFavoriteMapper favoriteMapper;

    public ArchiveServiceImpl(FoodArchiveMapper archiveMapper,
                              FoodCategoryMapper categoryMapper,
                              FoodFavoriteMapper favoriteMapper) {
        this.archiveMapper = archiveMapper;
        this.categoryMapper = categoryMapper;
        this.favoriteMapper = favoriteMapper;
    }

    @Override
    public PageResult<FoodArchiveVO> pageList(ArchiveQueryDTO dto) {
        Page<FoodArchive> page = archiveMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()),
                new LambdaQueryWrapper<FoodArchive>()
                        .eq(dto.getCategoryId() != null, FoodArchive::getCategoryId, dto.getCategoryId())
                        .and(StrUtil.isNotBlank(dto.getKeyword()), wrapper ->
                                wrapper.like(FoodArchive::getName, dto.getKeyword())
                                        .or()
                                        .like(FoodArchive::getRegion, dto.getKeyword()))
                        .orderByDesc(FoodArchive::getCreateTime)
                        .orderByDesc(FoodArchive::getId));
        List<Long> categoryIds = page.getRecords().stream().map(FoodArchive::getCategoryId).distinct().toList();
        Map<Long, String> categoryMap = buildCategoryMap(categoryIds);
        Page<FoodArchiveVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(item -> {
            FoodArchiveVO vo = new FoodArchiveVO();
            BeanUtils.copyProperties(item, vo);
            vo.setCategoryName(categoryMap.get(item.getCategoryId()));
            return vo;
        }).toList());
        return PageResult.from(voPage);
    }

    @Override
    public FoodArchiveDetailVO detail(Long id) {
        FoodArchive archive = archiveMapper.selectById(id);
        if (archive == null) {
            throw new BusinessException(404, "美食档案不存在");
        }
        archiveMapper.update(null, new LambdaUpdateWrapper<FoodArchive>()
                .eq(FoodArchive::getId, id)
                .setSql("view_count = view_count + 1"));
        FoodArchiveDetailVO vo = new FoodArchiveDetailVO();
        BeanUtils.copyProperties(archive, vo);
        vo.setViewCount((archive.getViewCount() == null ? 0 : archive.getViewCount()) + 1);
        FoodCategory category = categoryMapper.selectById(archive.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        Long userId = UserContext.getUserId();
        if (userId != null) {
            Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<FoodFavorite>()
                    .eq(FoodFavorite::getUserId, userId)
                    .eq(FoodFavorite::getArchiveId, id));
            vo.setFavorite(count != null && count > 0);
        } else {
            vo.setFavorite(false);
        }
        return vo;
    }

    @Override
    public void save(ArchiveSaveDTO dto) {
        FoodArchive archive = new FoodArchive();
        BeanUtils.copyProperties(dto, archive);
        if (dto.getId() == null) {
            archive.setViewCount(0);
            archiveMapper.insert(archive);
            return;
        }
        if (archiveMapper.selectById(dto.getId()) == null) {
            throw new BusinessException(404, "美食档案不存在");
        }
        archiveMapper.updateById(archive);
    }

    @Override
    public void delete(Long id) {
        favoriteMapper.delete(new LambdaQueryWrapper<FoodFavorite>().eq(FoodFavorite::getArchiveId, id));
        if (archiveMapper.deleteById(id) <= 0) {
            throw new BusinessException(404, "美食档案不存在");
        }
    }

    @Override
    public void favorite(Long archiveId) {
        if (archiveMapper.selectById(archiveId) == null) {
            throw new BusinessException(404, "美食档案不存在");
        }
        Long userId = UserContext.getUserId();
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<FoodFavorite>()
                .eq(FoodFavorite::getUserId, userId)
                .eq(FoodFavorite::getArchiveId, archiveId));
        if (count != null && count > 0) {
            return;
        }
        FoodFavorite favorite = new FoodFavorite();
        favorite.setUserId(userId);
        favorite.setArchiveId(archiveId);
        favoriteMapper.insert(favorite);
    }

    @Override
    public void unfavorite(Long archiveId) {
        favoriteMapper.delete(new LambdaQueryWrapper<FoodFavorite>()
                .eq(FoodFavorite::getUserId, UserContext.getUserId())
                .eq(FoodFavorite::getArchiveId, archiveId));
    }

    @Override
    public FoodArchive findBestMatchByName(String aiName) {
        if (StrUtil.isBlank(aiName)) {
            return null;
        }
        List<FoodArchive> archives = archiveMapper.selectList(new LambdaQueryWrapper<FoodArchive>()
                .like(FoodArchive::getName, aiName)
                .orderByDesc(FoodArchive::getIsHeritage)
                .orderByDesc(FoodArchive::getViewCount)
                .last("limit 5"));
        if (!archives.isEmpty()) {
            return archives.get(0);
        }
        return archiveMapper.selectOne(new LambdaQueryWrapper<FoodArchive>()
                .likeRight(FoodArchive::getIntro, aiName)
                .last("limit 1"));
    }

    private Map<Long, String> buildCategoryMap(List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return new HashMap<>();
        }
        return categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(FoodCategory::getId, FoodCategory::getName, (a, b) -> a));
    }
}
