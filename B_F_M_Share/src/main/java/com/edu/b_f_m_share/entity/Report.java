package com.edu.b_f_m_share.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 举报信息实体类
 * 对应表结构：t_report
 */
@Data
public class Report {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 举报用户ID (关联user.id)
     */
    private Long reportUserId;

    /**
     * 举报目标类型 (1=动态，2=评论，3=用户)
     */
    private Integer targetType;

    /**
     * 举报目标ID (moment/comment/user.id)
     */
    private Long targetId;

    /**
     * 被举报内容 (冗余存储)
     */
    private String targetContent;

    /**
     * 举报理由
     */
    private String reportContent;

    /**
     * 举报时间
     */
    private LocalDateTime reportTime;

    /**
     * 审核状态 (0=待审核，1=违规，2=合规)
     */
    private Integer auditStatus;

    /**
     * 审核管理员ID (关联user.id)
     */
    private Long auditAdminId;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 逻辑删除 (0=未删除，1=已删除)
     */
    private Integer isDeleted;
}