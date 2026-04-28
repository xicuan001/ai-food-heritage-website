package com.example.aifoodheritage.vo.ai;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AiRecognitionResult {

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

    private List<String> similarityFoods;
}
