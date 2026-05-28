package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 月度报告实体类
 * 对应数据库表 monthly_report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyReport implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 报告年份
     */
    private Integer year;

    /**
     * 报告月份
     */
    private Integer month;

    /**
     * 报告标题
     */
    private String title;

    /**
     * 报告摘要
     */
    private String summary;

    /**
     * 图书统计数据（JSON格式）
     * 包含：读过数量、在读数量、想读数量、评价数量、平均评分、最爱图书、最爱作者、最爱分类
     */
    private String bookStats;

    /**
     * 电影统计数据（JSON格式）
     * 包含：看过数量、在看数量、想看数量、评价数量、平均评分、最爱电影、最爱导演、最爱演员、最爱分类
     */
    private String filmStats;

    /**
     * 音乐统计数据（JSON格式）
     * 包含：听过数量、在听数量、想听数量、评价数量、平均评分、最爱音乐、最爱歌手、最爱专辑、最爱分类
     */
    private String musicStats;

    /**
     * 总览数据（JSON格式）
     * 包含：总作品数、总评价数、总评分、活跃天数、每日分布、类型分布、总结语
     */
    private String overview;

    /**
     * 生成时间
     */
    private LocalDateTime generateTime;

    /**
     * 创建时间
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
}