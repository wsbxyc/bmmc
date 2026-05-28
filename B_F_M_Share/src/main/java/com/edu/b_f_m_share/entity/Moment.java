package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 动态实体（对应数据库表 t_moment）
 * 支撑首页动态展示、动态发布、动态详情等功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Moment implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 发布用户ID
     */
    private Long userId;

    /**
     * 动态内容
     */
    private String content;

    /**
     * 动态图片（多个用逗号分隔）
     */
    private String images;

    /**
     * 可见性：0-所有人可见，1-好友可见，2-仅自己可见
     */
    private Integer visibility;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 收藏数
     */
    private Integer collectCount;

    /**
     * 发布时间
     */
    // 缺少这两个注解导致时间字段没有自动填充

    private LocalDateTime publishTime;

    /**
     * 更新时间
     */

    private LocalDateTime updateTime;
    /**
     * 审核状态：0=待审核，1=已通过，2=已驳回
     */
    private Integer auditStatus;

    /**
     * 检测到的违禁词，多个用逗号分隔
     */
    private String violationWords;

    /**
     * 逻辑删除（0=未删除，1=已删除）
     */
    private Integer isDeleted;
}