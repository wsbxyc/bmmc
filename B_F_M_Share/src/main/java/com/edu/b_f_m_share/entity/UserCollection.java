package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏实体（对应数据库表 t_collection）
 * 支撑动态收藏、我的收藏管理功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCollection implements Serializable {
    private static final long serialVersionUID = 1L;

    // 主键ID（）
    private Long id;

    // 收藏用户ID（对应 SysUser.id）
    private Long userId;

    // 关联动态ID（对应 Moment.id）
    private Long momentId;

    // 收藏时间
    private LocalDateTime collectTime;

    // 逻辑删除（0=有效，1=取消收藏）
    private Integer isDeleted;
}