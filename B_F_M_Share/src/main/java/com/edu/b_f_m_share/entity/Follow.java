package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 关注实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Follow implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 关注的用户ID */
    private Long followingId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 是否删除（0-未删除，1-已删除） */
    private Integer isDeleted;
}