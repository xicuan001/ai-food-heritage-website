package com.example.aifoodheritage.vo.shop;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FoodShopVO {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

    private Long archiveId;

    private String address;

    private String businessHours;

    private String phone;

    private String intro;

    private String coverImage;

    private String navigationUrl;

    private Double averageScore;

    private LocalDateTime createTime;
}
