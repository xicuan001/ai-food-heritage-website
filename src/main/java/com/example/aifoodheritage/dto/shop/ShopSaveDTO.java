package com.example.aifoodheritage.dto.shop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopSaveDTO {

    private Long id;

    @NotBlank(message = "店铺名称不能为空")
    private String name;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private Long archiveId;

    @NotBlank(message = "地址不能为空")
    private String address;

    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    @NotBlank(message = "营业时间不能为空")
    private String businessHours;

    private String phone;

    private String intro;

    private String coverImage;

    private String navigationUrl;
}
