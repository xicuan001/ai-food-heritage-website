package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.dto.auth.LoginDTO;
import com.example.aifoodheritage.dto.auth.RegisterDTO;
import com.example.aifoodheritage.entity.User;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.UserMapper;
import com.example.aifoodheritage.service.AuthService;
import com.example.aifoodheritage.util.JwtUtils;
import com.example.aifoodheritage.util.UserContext;
import com.example.aifoodheritage.vo.auth.LoginVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    private final JwtUtils jwtUtils;

    public AuthServiceImpl(UserMapper userMapper, JwtUtils jwtUtils) {
        this.userMapper = userMapper;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRole("user");
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername())
                .eq(User::getPassword, dto.getPassword())
                .last("limit 1"));
        if (user == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setToken(jwtUtils.createToken(user.getId(), user.getUsername(), user.getRole()));
        return vo;
    }

    @Override
    public UserInfoVO getCurrentUser() {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
