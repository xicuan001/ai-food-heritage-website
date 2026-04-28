package com.example.aifoodheritage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_recognition_record")
public class AiRecognitionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String imageUrl;

    private String aiName;

    private BigDecimal confidence;

    private String description;

    private String foodCategory;

    private String region;

    private Integer isHeritage;

    private String intro;

    private String history;

    private String ingredients;

    private String custom;

    private String processText;

    private String similarityFoods;

    private Long archiveId;

    private LocalDateTime createTime;
}
