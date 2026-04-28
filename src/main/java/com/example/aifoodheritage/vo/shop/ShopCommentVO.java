package com.example.aifoodheritage.vo.shop;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShopCommentVO {

    private Long id;

    private Long shopId;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private Integer score;

    private String content;

    private LocalDateTime createTime;
}
