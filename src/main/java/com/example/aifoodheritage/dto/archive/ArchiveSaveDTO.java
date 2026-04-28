package com.example.aifoodheritage.dto.archive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArchiveSaveDTO {

    private Long id;

    @NotBlank(message = "美食名称不能为空")
    private String name;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank(message = "所属地区不能为空")
    private String region;

    @NotNull(message = "是否非遗不能为空")
    private Integer isHeritage;

    @NotBlank(message = "简介不能为空")
    private String intro;

    private String history;

    private String ingredients;

    private String custom;

    private String processText;

    private String coverImage;

    private String audioUrl;
}
