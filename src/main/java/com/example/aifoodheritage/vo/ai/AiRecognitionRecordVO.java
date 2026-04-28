package com.example.aifoodheritage.vo.ai;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AiRecognitionRecordVO {

    private Long recordId;

    private String imageUrl;

    private String aiName;

    private BigDecimal confidence;

    private Long archiveId;

    private String foodName;

    private String foodCategory;

    private String region;

    private Integer isHeritage;

    private String description;

    private String intro;

    private String history;

    private String ingredients;

    private String custom;

    private String processText;

    private List<String> similarityFoods;

    private LocalDateTime createTime;
}
