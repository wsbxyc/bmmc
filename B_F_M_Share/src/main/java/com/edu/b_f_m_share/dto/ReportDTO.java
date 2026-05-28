package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 举报数据传输对象
 */
@Data
@ApiModel(value = "举报参数", description = "用户提交举报时的请求参数")
public class ReportDTO {

    @NotNull(message = "目标类型不能为空")
    @ApiModelProperty(value = "目标类型：1-动态，2-评论，3-用户", required = true)
    private Integer targetType;

    @ApiModelProperty(value = "举报目标ID", required = true, example = "2001")
    @NotNull(message = "举报目标ID不能为空")
    @Min(value = 1, message = "目标ID必须大于0")
    private Long targetId;

    @ApiModelProperty(value = "被举报内容（冗余存储）", example = "这是一条违规内容")
    @Size(max = 1000, message = "被举报内容长度不能超过1000个字符")
    private String targetContent;

    @ApiModelProperty(value = "举报理由", required = true, example = "包含不良信息")
    @NotNull(message = "举报理由不能为空")
    @Size(min = 5, max = 500, message = "举报理由长度必须在5-500个字符之间")
    private String reportContent;
}