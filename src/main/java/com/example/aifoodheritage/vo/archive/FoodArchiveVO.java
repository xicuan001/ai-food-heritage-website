package com.example.aifoodheritage.vo.archive;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FoodArchiveVO {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

    private String region;

    private Integer isHeritage;

    private String intro;

    private String coverImage;

    private Integer viewCount;

    private LocalDateTime createTime;
}
