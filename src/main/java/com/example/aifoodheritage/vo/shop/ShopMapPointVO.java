package com.example.aifoodheritage.vo.shop;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopMapPointVO {

    private Long id;

    private String name;

    private String categoryName;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String businessHours;

    private String navigationUrl;

    private String coverImage;
}
