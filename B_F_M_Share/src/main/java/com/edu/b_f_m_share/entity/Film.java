package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 电影实体类
 */
@Data
public class Film {
    /** 电影ID */
    private Long id;

    /** 电影名称 */
    private String filmName;

    /** 导演 */
    private String director;

    /** 主演 */
    private String actors;

    /** 上映日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date releaseDate;

    /** 封面图片URL */
    private String coverUrl;

    /** 简介 */
    private String intro;

    /** 平均评分 */
    private Double averageScore;

    /** 分类（剧情/喜剧/动作等） */
    private String category;

    /** 片长（分钟） */
    private Integer duration;

    /** 上映状态（0-已下架，1-正在上映，2-即将上映） */
    private Integer releaseStatus;

    /** 榜单类型（1-高分电影） */
    private Integer rankType;

    /** 评论数量 */
    private Integer commentCount;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 是否删除（0-未删除，1-已删除） */
    private Integer isDeleted;
}