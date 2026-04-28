package com.example.aifoodheritage.dto.comment;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShopCommentSaveDTO {

    @NotNull(message = "店铺ID不能为空")
    private Long shopId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    private Integer score;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}
