package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 音乐实体类
 * 对应数据库表 music
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Music implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 音乐名称
     */
    private String musicName;

    /**
     * 歌手
     */
    private String singer;

    /**
     * 专辑
     */
    private String album;

    /**
     * 封面URL（Nginx托管路径）
     */
    private String coverUrl;

    /**
     * 音乐简介
     */
    private String intro;

    /**
     * 平均评分（0-10分，自动计算）
     */
    private BigDecimal averageScore;

    /**
     * 分类（如"流行"、"摇滚"、"古典"）
     */
    private String category;

    /**
     * 时长（秒）
     */
    private Integer duration;

    /**
     * 榜单类型（1=热歌，2=飙升，3=新歌）
     */
    private Integer rankType;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 入库时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除（0=未删除，1=已删除）
     */
    private Integer isDeleted;
    // 是否同步到动态
    private Integer syncToMoment;
}