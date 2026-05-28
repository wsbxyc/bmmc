package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户图书关联实体类
 * 记录用户的图书状态（想读/在读/读过）
 */
@Data
public class UserBook {
    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 图书ID */
    private Long bookId;

    /** 状态：1-想读，2-在读，3-读过 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 是否删除（0-未删除，1-已删除） */
    private Integer isDeleted;
}