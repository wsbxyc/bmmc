package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 好友关系实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friendship {
    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 好友ID */
    private Long friendId;

    /** 备注名称 */
    private String remark;

    /** 状态：0-待确认，1-已确认，2-已拉黑 */
    private Integer status;

    /** 创建时间（成为好友时间） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 是否删除：0-未删除，1-已删除 */
    private Integer isDeleted;
}