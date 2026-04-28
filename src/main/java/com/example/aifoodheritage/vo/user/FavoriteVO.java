package com.example.aifoodheritage.vo.user;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {

    private Long favoriteId;

    private Long archiveId;

    private String archiveName;

    private String categoryName;

    private String region;

    private String coverImage;

    private LocalDateTime createTime;
}
