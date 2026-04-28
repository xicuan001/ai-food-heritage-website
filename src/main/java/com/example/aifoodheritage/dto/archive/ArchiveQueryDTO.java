package com.example.aifoodheritage.dto.archive;

import lombok.Data;

@Data
public class ArchiveQueryDTO {

    private Long current = 1L;

    private Long size = 10L;

    private Long categoryId;

    private String keyword;
}
