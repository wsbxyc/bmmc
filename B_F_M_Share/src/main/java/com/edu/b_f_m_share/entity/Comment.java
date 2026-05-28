package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 目标类型：0-动态，1-图书，2-电影，3-音乐
     */
    private Integer targetType;

    /**
     * 关联目标ID
     */
    private Long targetId;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评分（1-5星）
     */
    private Integer rating;

    /**
     * 回复的评论ID，0表示主评论
     */
    private Long replyCommentId;

    /**
     * 回复的目标用户ID
     */
    private Long replyUserId;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 回复数
     */
    private Integer replyCount;

    /**
     * 状态：0-删除，1-正常
     */
    private Integer status;

    /**
     * 是否同步到动态：0-不同步，1-同步
     * 注意：数据库中是tinyint，Java中用Integer
     */
    private Integer syncToMoment;
    /**
     * 审核状态：0=待审核，1=已通过，2=已驳回
     */
    private Integer auditStatus;

    /**
     * 检测到的违禁词，多个用逗号分隔
     */
    private String violationWords;
    
    /**
     * 评论图片，多个图片URL用逗号分隔
     */
    private String images;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}