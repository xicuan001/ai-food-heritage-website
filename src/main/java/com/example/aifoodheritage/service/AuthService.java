package com.example.aifoodheritage.service;

import com.example.aifoodheritage.dto.auth.LoginDTO;
import com.example.aifoodheritage.dto.auth.RegisterDTO;
import com.example.aifoodheritage.vo.auth.LoginVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;

public interface AuthService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserInfoVO getCurrentUser();
}
