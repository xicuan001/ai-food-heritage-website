package com.example.aifoodheritage.vo.archive;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FoodArchiveDetailVO {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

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

    private Boolean favorite;

    private LocalDateTime createTime;
}
