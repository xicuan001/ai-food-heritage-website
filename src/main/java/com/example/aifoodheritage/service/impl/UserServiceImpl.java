package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.dto.user.UserProfileUpdateDTO;
import com.example.aifoodheritage.entity.FoodArchive;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.entity.FoodFavorite;
import com.example.aifoodheritage.entity.User;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.FoodArchiveMapper;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.mapper.FoodFavoriteMapper;
import com.example.aifoodheritage.mapper.UserMapper;
import com.example.aifoodheritage.service.RecognitionRecordService;
import com.example.aifoodheritage.service.UserService;
import com.example.aifoodheritage.util.UserContext;
import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import com.example.aifoodheritage.vo.user.FavoriteVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    private final FoodFavoriteMapper favoriteMapper;

    private final FoodArchiveMapper archiveMapper;

    private final FoodCategoryMapper categoryMapper;

    private final RecognitionRecordService recognitionRecordService;

    public UserServiceImpl(UserMapper userMapper,
                           FoodFavoriteMapper favoriteMapper,
                           FoodArchiveMapper archiveMapper,
                           FoodCategoryMapper categoryMapper,
                           RecognitionRecordService recognitionRecordService) {
        this.userMapper = userMapper;
        this.favoriteMapper = favoriteMapper;
        this.archiveMapper = archiveMapper;
        this.categoryMapper = categoryMapper;
        this.recognitionRecordService = recognitionRecordService;
    }

    @Override
    public UserInfoVO updateProfile(UserProfileUpdateDTO dto) {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setPhone(dto.getPhone());
        userMapper.updateById(user);
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public List<FavoriteVO> getMyFavorites() {
        List<FoodFavorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<FoodFavorite>()
                .eq(FoodFavorite::getUserId, UserContext.getUserId())
                .orderByDesc(FoodFavorite::getCreateTime, FoodFavorite::getId));
        List<FavoriteVO> result = new ArrayList<>();
        for (FoodFavorite favorite : favorites) {
            FoodArchive archive = archiveMapper.selectById(favorite.getArchiveId());
            if (archive == null) {
                continue;
            }
            FoodCategory category = categoryMapper.selectById(archive.getCategoryId());
            FavoriteVO vo = new FavoriteVO();
            vo.setFavoriteId(favorite.getId());
            vo.setArchiveId(archive.getId());
            vo.setArchiveName(archive.getName());
            vo.setCategoryName(category == null ? null : category.getName());
            vo.setRegion(archive.getRegion());
            vo.setCoverImage(archive.getCoverImage());
            vo.setCreateTime(favorite.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<AiRecognitionRecordVO> getMyRecognitionRecords() {
        return recognitionRecordService.listByCurrentUser();
    }
}
