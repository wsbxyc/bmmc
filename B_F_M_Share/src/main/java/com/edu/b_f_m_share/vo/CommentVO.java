package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论VO
 * 用于返回评论数据的视图对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentVO {

    @ApiModelProperty(value = "评论ID")
    private Long commentId;

    @ApiModelProperty(value = "目标类型（0-动态，1-图书，2-电影，3-音乐）")
    private Integer targetType;

    @ApiModelProperty(value = "目标ID")
    private Long targetId;

    @ApiModelProperty(value = "目标名称（动态内容/书名/电影名/音乐名）")
    private String targetName;

    @ApiModelProperty(value = "目标封面图")
    private String targetCover;

    @ApiModelProperty(value = "评论用户ID")
    private Long userId;

    @ApiModelProperty(value = "评论用户名")
    private String username;

    @ApiModelProperty(value = "评论用户头像")
    private String userAvatar;

    @ApiModelProperty(value = "评论内容")
    private String commentContent;
    
    @ApiModelProperty(value = "评论图片（多个图片URL用逗号分隔）")
    private String images;

    @ApiModelProperty(value = "评分（书影音评论时有效）")
    private Integer rating;

    @ApiModelProperty(value = "回复的评论ID")
    private Long replyCommentId;

    @ApiModelProperty(value = "回复的用户名")
    private String replyUsername;

    @ApiModelProperty(value = "评论时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime commentTime;

    @ApiModelProperty(value = "点赞数")
    private Integer likeCount;

    @ApiModelProperty(value = "回复数")
    private Integer replyCount;

    @ApiModelProperty(value = "当前用户是否点赞")
    private Boolean isLiked;

    @ApiModelProperty(value = "当前用户是否有权限删除")
    private Boolean canDelete;

    @ApiModelProperty(value = "审核状态：0=待审核，1=已通过，2=已驳回")
    private Integer auditStatus;

    @ApiModelProperty(value = "子评论（回复列表）")
    private List<CommentVO> replies;
}