package com.edu.b_f_m_share.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class CommentUpdateDTO {
    @NotBlank(message = "评论内容不能为空")
    private String commentContent;  // 与前端字段名匹配

    private Integer rating;
}