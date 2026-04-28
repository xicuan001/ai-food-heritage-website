package com.example.aifoodheritage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("food_shop")
public class FoodShop {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long categoryId;

    private Long archiveId;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String businessHours;

    private String phone;

    private String intro;

    private String coverImage;

    private String navigationUrl;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
