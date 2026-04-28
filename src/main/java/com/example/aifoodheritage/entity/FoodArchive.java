package com.example.aifoodheritage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("food_archive")
public class FoodArchive {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long categoryId;

    private String region;

    private Integer isHeritage;

    private String intro;

    private String history;

    private String ingredients;

    private String custom;

    private String processText;

    private String coverImage;

    private String audioUrl;

    private Integer viewCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
