package com.example.aifoodheritage.vo.shop;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class FoodShopDetailVO {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

    private Long archiveId;

    private String archiveName;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String businessHours;

    private String phone;

    private String intro;

    private String coverImage;

    private String navigationUrl;

    private Double averageScore;

    private Integer commentCount;

    private List<ShopCommentVO> comments;

    private LocalDateTime createTime;
}
