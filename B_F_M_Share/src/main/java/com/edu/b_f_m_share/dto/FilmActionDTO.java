package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;

/**
 * 电影统一操作DTO
 * 一次请求完成所有电影相关操作：状态修改、评分、评论、同步到动态
 */
@Data
@ApiModel(value = "电影统一操作参数", description = "一次请求完成所有电影相关操作")
public class FilmActionDTO {

    @NotNull(message = "电影ID不能为空")
    @ApiModelProperty(value = "电影ID", required = true, example = "1")
    private Long filmId;

    @Min(value = 1, message = "状态值必须为1-3")
    @Max(value = 3, message = "状态值必须为1-3")
    @ApiModelProperty(value = "用户状态：1-想看，2-在看，3-看过（不传则不修改状态）", example = "2")
    private Integer status;

    @Min(value = 1, message = "评分必须为1-10分")
    @Max(value = 10, message = "评分必须为1-10分")
    @ApiModelProperty(value = "评分（1-10分，5星展示，不传则不评分）", example = "9")
    private Integer rating;

    @Size(max = 500, message = "评论内容不能超过500字")
    @ApiModelProperty(value = "评论内容（不传则不评论）", example = "这部电影非常精彩！")
    private String content;

    @ApiModelProperty(value = "是否同步到动态：true-同步，false-不同步", example = "true")
    private Boolean syncToMoment = false;

    @ApiModelProperty(value = "动态可见性（当syncToMoment=true时有效：0-所有人可见，1-好友可见，2-仅自己可见）", example = "0")
    private Integer momentVisibility = 0;

    @ApiModelProperty(hidden = true)
    private Long userId;
}
