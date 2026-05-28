package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 评论DTO
 * 用于接收评论发布请求的参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "评论参数")
public class CommentDTO {

    @ApiModelProperty(hidden = true)
    private Long userId;

    @NotNull(message = "目标类型不能为空")
    @ApiModelProperty(value = "目标类型（0-动态，1-图书，2-电影，3-音乐）", required = true, example = "1")
    private Integer targetType;

    @NotNull(message = "目标ID不能为空")
    @ApiModelProperty(value = "目标ID", required = true, example = "1")
    private Long targetId;

    @ApiModelProperty(value = "评论内容（允许只评分不写评论）", required = false, example = "这是一条评论")
    private String commentContent;

    @Min(value = 1, message = "评分最小为1分")
    @Max(value = 10, message = "评分最大为10分")
    @ApiModelProperty(value = "评分（仅书影音评论时有效，1-10分，5星展示）", example = "9")
    private Integer rating;

    @ApiModelProperty(value = "回复的评论ID（0表示主评论）", example = "0")
    private Long replyCommentId = 0L;

    @ApiModelProperty(value = "是否同步到动态首页", example = "true")
    private Boolean syncToMoment = false;

    @ApiModelProperty(value = "动态可见性（当syncToMoment=true时有效：0-所有人可见，1-好友可见，2-仅自己可见）", example = "0")
    private Integer momentVisibility = 0;
    
    @ApiModelProperty(value = "评论图片（多个图片URL用逗号分隔）", example = "http://localhost:8888/images/moments/123.jpg,http://localhost:8888/images/moments/456.jpg")
    private String images;

    /**
     * 获取评论类型
     */
    public Integer getCommentType() {
        return targetType;
    }

    /**
     * 判断是否为主评论
     */
    public boolean isMainComment() {
        return replyCommentId == null || replyCommentId == 0;
    }

    /**
     * 判断是否为回复评论
     */
    public boolean isReplyComment() {
        return replyCommentId != null && replyCommentId > 0;
    }

    /**
     * 判断是否为书影音评论
     */
    public boolean isMediaComment() {
        return targetType != null && targetType > 0;
    }

    /**
     * 判断是否为动态评论
     */
    public boolean isMomentComment() {
        return targetType != null && targetType == 0;
    }
}
