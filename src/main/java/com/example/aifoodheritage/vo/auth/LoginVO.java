package com.example.aifoodheritage.vo.auth;

import lombok.Data;

@Data
public class LoginVO {

    private Long userId;

    private String username;

    private String nickname;

    private String role;

    private String token;
}
