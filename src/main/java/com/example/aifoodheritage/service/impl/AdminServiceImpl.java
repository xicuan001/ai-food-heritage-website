package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.entity.AiRecognitionRecord;
import com.example.aifoodheritage.entity.User;
import com.example.aifoodheritage.mapper.AiRecognitionRecordMapper;
import com.example.aifoodheritage.mapper.FoodArchiveMapper;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.mapper.FoodShopMapper;
import com.example.aifoodheritage.mapper.ShopCommentMapper;
import com.example.aifoodheritage.mapper.UserMapper;
import com.example.aifoodheritage.service.AdminService;
import com.example.aifoodheritage.vo.admin.AdminOverviewVO;
import com.example.aifoodheritage.vo.admin.AdminRecognitionVO;
import com.example.aifoodheritage.vo.admin.AdminUserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private final FoodArchiveMapper foodArchiveMapper;

    private final FoodCategoryMapper foodCategoryMapper;

    private final FoodShopMapper foodShopMapper;

    private final UserMapper userMapper;

    private final AiRecognitionRecordMapper aiRecognitionRecordMapper;

    private final ShopCommentMapper shopCommentMapper;

    public AdminServiceImpl(FoodArchiveMapper foodArchiveMapper,
                            FoodCategoryMapper foodCategoryMapper,
                            FoodShopMapper foodShopMapper,
                            UserMapper userMapper,
                            AiRecognitionRecordMapper aiRecognitionRecordMapper,
                            ShopCommentMapper shopCommentMapper) {
        this.foodArchiveMapper = foodArchiveMapper;
        this.foodCategoryMapper = foodCategoryMapper;
        this.foodShopMapper = foodShopMapper;
        this.userMapper = userMapper;
        this.aiRecognitionRecordMapper = aiRecognitionRecordMapper;
        this.shopCommentMapper = shopCommentMapper;
    }

    @Override
    public AdminOverviewVO overview() {
        AdminOverviewVO vo = new AdminOverviewVO();
        vo.setArchiveCount(foodArchiveMapper.selectCount(null));
        vo.setCategoryCount(foodCategoryMapper.selectCount(null));
        vo.setShopCount(foodShopMapper.selectCount(null));
        vo.setUserCount(userMapper.selectCount(null));
        vo.setRecognitionCount(aiRecognitionRecordMapper.selectCount(null));
        vo.setCommentCount(shopCommentMapper.selectCount(null));
        return vo;
    }

    @Override
    public List<AdminRecognitionVO> recognitionList() {
        return aiRecognitionRecordMapper.selectList(new LambdaQueryWrapper<AiRecognitionRecord>()
                        .orderByDesc(AiRecognitionRecord::getCreateTime, AiRecognitionRecord::getId))
                .stream()
                .map(record -> {
                    AdminRecognitionVO vo = new AdminRecognitionVO();
                    BeanUtils.copyProperties(record, vo);
                    User user = userMapper.selectById(record.getUserId());
                    if (user != null) {
                        vo.setUsername(user.getUsername());
                        vo.setNickname(user.getNickname());
                    }
                    return vo;
                })
                .toList();
    }

    @Override
    public List<AdminUserVO> userList() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .orderByDesc(User::getCreateTime, User::getId))
                .stream()
                .map(user -> {
                    AdminUserVO vo = new AdminUserVO();
                    BeanUtils.copyProperties(user, vo);
                    return vo;
                })
                .toList();
    }
}
