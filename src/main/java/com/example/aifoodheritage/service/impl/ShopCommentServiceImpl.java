package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.dto.comment.ShopCommentSaveDTO;
import com.example.aifoodheritage.entity.ShopComment;
import com.example.aifoodheritage.entity.User;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.ShopCommentMapper;
import com.example.aifoodheritage.mapper.UserMapper;
import com.example.aifoodheritage.service.ShopCommentService;
import com.example.aifoodheritage.util.UserContext;
import com.example.aifoodheritage.vo.shop.ShopCommentVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShopCommentServiceImpl implements ShopCommentService {

    private final ShopCommentMapper shopCommentMapper;

    private final UserMapper userMapper;

    public ShopCommentServiceImpl(ShopCommentMapper shopCommentMapper, UserMapper userMapper) {
        this.shopCommentMapper = shopCommentMapper;
        this.userMapper = userMapper;
    }

    @Override
    public void addComment(ShopCommentSaveDTO dto) {
        Long count = shopCommentMapper.selectCount(new LambdaQueryWrapper<ShopComment>()
                .eq(ShopComment::getShopId, dto.getShopId())
                .eq(ShopComment::getUserId, UserContext.getUserId()));
        if (count != null && count > 0) {
            throw new BusinessException(400, "同一店铺只允许评论一次");
        }
        ShopComment comment = new ShopComment();
        comment.setShopId(dto.getShopId());
        comment.setUserId(UserContext.getUserId());
        comment.setScore(dto.getScore());
        comment.setContent(dto.getContent());
        shopCommentMapper.insert(comment);
    }

    @Override
    public List<ShopCommentVO> listByShopId(Long shopId) {
        return convert(shopCommentMapper.selectList(new LambdaQueryWrapper<ShopComment>()
                .eq(ShopComment::getShopId, shopId)
                .orderByDesc(ShopComment::getCreateTime, ShopComment::getId)));
    }

    @Override
    public List<ShopCommentVO> listAll() {
        return convert(shopCommentMapper.selectList(new LambdaQueryWrapper<ShopComment>()
                .orderByDesc(ShopComment::getCreateTime, ShopComment::getId)));
    }

    @Override
    public void delete(Long id) {
        if (shopCommentMapper.deleteById(id) <= 0) {
            throw new BusinessException(404, "评论不存在");
        }
    }

    private List<ShopCommentVO> convert(List<ShopComment> comments) {
        List<ShopCommentVO> result = new ArrayList<>();
        for (ShopComment comment : comments) {
            ShopCommentVO vo = new ShopCommentVO();
            vo.setId(comment.getId());
            vo.setShopId(comment.getShopId());
            vo.setUserId(comment.getUserId());
            vo.setScore(comment.getScore());
            vo.setContent(comment.getContent());
            vo.setCreateTime(comment.getCreateTime());
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            result.add(vo);
        }
        return result;
    }
}
