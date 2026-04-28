package com.example.aifoodheritage.vo.admin;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminRecognitionVO {

    private Long id;

    private String username;

    private String nickname;

    private String imageUrl;

    private String aiName;

    private BigDecimal confidence;

    private String description;

    private Long archiveId;

    private LocalDateTime createTime;
}
