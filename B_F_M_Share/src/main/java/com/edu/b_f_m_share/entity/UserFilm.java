package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户电影关联实体类
 * 记录用户的电影状态
 */
@Data
public class UserFilm {
    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 电影ID */
    private Long filmId;

    /** 状态：1-想看，2-在看，3-看过 */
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