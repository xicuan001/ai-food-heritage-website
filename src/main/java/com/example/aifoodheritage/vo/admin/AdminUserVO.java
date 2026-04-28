package com.example.aifoodheritage.vo.admin;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserVO {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private String phone;

    private String role;

    private LocalDateTime createTime;
}
