package com.example.aifoodheritage.dto.shop;

import lombok.Data;

@Data
public class ShopQueryDTO {

    private Long current = 1L;

    private Long size = 10L;

    private String keyword;

    private Long categoryId;
}
