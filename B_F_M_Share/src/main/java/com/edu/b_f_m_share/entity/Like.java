package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞实体（对应数据库表 t_like）
 * 支撑动态点赞、评论点赞、我的点赞管理功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Like implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（自增）
     */
    private Long id;

    /**
     * 点赞用户ID（user.id）
     */
    private Long userId;

    /**
     * 目标ID（动态ID或评论ID）
     */
    private Long targetId;

    /**
     * 目标类型：0-动态，1-评论
     */
    private Integer targetType;

    /**
     * 点赞时间
     */
    private LocalDateTime likeTime;

    /**
     * 逻辑删除（0=有效，1=取消点赞）
     */
    private Integer isDeleted;
}