package com.example.aifoodheritage.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.shop.ShopQueryDTO;
import com.example.aifoodheritage.dto.shop.ShopSaveDTO;
import com.example.aifoodheritage.entity.FoodArchive;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.entity.FoodShop;
import com.example.aifoodheritage.entity.ShopComment;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.FoodArchiveMapper;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.mapper.FoodShopMapper;
import com.example.aifoodheritage.mapper.ShopCommentMapper;
import com.example.aifoodheritage.service.FoodShopService;
import com.example.aifoodheritage.service.ShopCommentService;
import com.example.aifoodheritage.vo.shop.FoodShopDetailVO;
import com.example.aifoodheritage.vo.shop.FoodShopVO;
import com.example.aifoodheritage.vo.shop.ShopMapPointVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodShopServiceImpl implements FoodShopService {

    private final FoodShopMapper shopMapper;

    private final FoodCategoryMapper categoryMapper;

    private final FoodArchiveMapper archiveMapper;

    private final ShopCommentMapper shopCommentMapper;

    private final ShopCommentService shopCommentService;

    public FoodShopServiceImpl(FoodShopMapper shopMapper,
                               FoodCategoryMapper categoryMapper,
                               FoodArchiveMapper archiveMapper,
                               ShopCommentMapper shopCommentMapper,
                               ShopCommentService shopCommentService) {
        this.shopMapper = shopMapper;
        this.categoryMapper = categoryMapper;
        this.archiveMapper = archiveMapper;
        this.shopCommentMapper = shopCommentMapper;
        this.shopCommentService = shopCommentService;
    }

    @Override
    public PageResult<FoodShopVO> pageList(ShopQueryDTO dto) {
        Page<FoodShop> page = shopMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()),
                new LambdaQueryWrapper<FoodShop>()
                        .eq(dto.getCategoryId() != null, FoodShop::getCategoryId, dto.getCategoryId())
                        .and(StrUtil.isNotBlank(dto.getKeyword()), wrapper ->
                                wrapper.like(FoodShop::getName, dto.getKeyword())
                                        .or()
                                        .like(FoodShop::getAddress, dto.getKeyword()))
                        .orderByDesc(FoodShop::getCreateTime)
                        .orderByDesc(FoodShop::getId));
        Page<FoodShopVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertSimple).toList());
        return PageResult.from(voPage);
    }

    @Override
    public FoodShopDetailVO detail(Long id) {
        FoodShop shop = shopMapper.selectById(id);
        if (shop == null) {
            throw new BusinessException(404, "店铺不存在");
        }
        FoodShopDetailVO vo = new FoodShopDetailVO();
        BeanUtils.copyProperties(shop, vo);
        FoodCategory category = categoryMapper.selectById(shop.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        if (shop.getArchiveId() != null) {
            FoodArchive archive = archiveMapper.selectById(shop.getArchiveId());
            vo.setArchiveName(archive == null ? null : archive.getName());
        }
        List<ShopComment> comments = shopCommentMapper.selectList(new LambdaQueryWrapper<ShopComment>()
                .eq(ShopComment::getShopId, id));
        vo.setCommentCount(comments.size());
        vo.setAverageScore(calculateAverage(comments));
        vo.setComments(shopCommentService.listByShopId(id));
        return vo;
    }

    @Override
    public List<ShopMapPointVO> mapPoints() {
        return shopMapper.selectList(new LambdaQueryWrapper<FoodShop>()
                        .orderByDesc(FoodShop::getCreateTime)
                        .orderByDesc(FoodShop::getId))
                .stream()
                .map(shop -> {
                    ShopMapPointVO vo = new ShopMapPointVO();
                    BeanUtils.copyProperties(shop, vo);
                    FoodCategory category = categoryMapper.selectById(shop.getCategoryId());
                    vo.setCategoryName(category == null ? null : category.getName());
                    return vo;
                })
                .toList();
    }

    @Override
    public void save(ShopSaveDTO dto) {
        FoodShop shop = new FoodShop();
        BeanUtils.copyProperties(dto, shop);
        if (dto.getId() == null) {
            shopMapper.insert(shop);
            return;
        }
        if (shopMapper.selectById(dto.getId()) == null) {
            throw new BusinessException(404, "店铺不存在");
        }
        shopMapper.updateById(shop);
    }

    @Override
    public void delete(Long id) {
        shopCommentMapper.delete(new LambdaQueryWrapper<ShopComment>().eq(ShopComment::getShopId, id));
        if (shopMapper.deleteById(id) <= 0) {
            throw new BusinessException(404, "店铺不存在");
        }
    }

    private FoodShopVO convertSimple(FoodShop shop) {
        FoodShopVO vo = new FoodShopVO();
        BeanUtils.copyProperties(shop, vo);
        FoodCategory category = categoryMapper.selectById(shop.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        List<ShopComment> comments = shopCommentMapper.selectList(new LambdaQueryWrapper<ShopComment>()
                .eq(ShopComment::getShopId, shop.getId()));
        vo.setAverageScore(calculateAverage(comments));
        return vo;
    }

    private Double calculateAverage(List<ShopComment> comments) {
        if (comments == null || comments.isEmpty()) {
            return 0D;
        }
        return comments.stream().mapToInt(ShopComment::getScore).average().orElse(0D);
    }
}
