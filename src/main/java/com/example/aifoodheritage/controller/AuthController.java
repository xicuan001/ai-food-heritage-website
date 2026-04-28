package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.dto.auth.LoginDTO;
import com.example.aifoodheritage.dto.auth.RegisterDTO;
import com.example.aifoodheritage.service.AuthService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.auth.LoginVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return ApiResponse.success("注册成功", null);
    }

    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return ApiResponse.success(authService.login(dto));
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoVO> me() {
        AuthUtils.requireLogin();
        return ApiResponse.success(authService.getCurrentUser());
    }
}
