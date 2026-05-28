package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 月度报告VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("月度报告信息")
public class MonthlyReportVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("报告ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("报告标题")
    private String title;

    @ApiModelProperty("报告摘要")
    private String summary;

    @ApiModelProperty("年份")
    private Integer year;

    @ApiModelProperty("月份")
    private Integer month;

    @ApiModelProperty("图书统计数据")
    private BookStatsVO bookStats;

    @ApiModelProperty("电影统计数据")
    private FilmStatsVO filmStats;

    @ApiModelProperty("音乐统计数据")
    private MusicStatsVO musicStats;

    @ApiModelProperty("总览数据")
    private OverviewVO overview;

    @ApiModelProperty("生成时间")
    private LocalDateTime generateTime;

    /**
     * 图书统计VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookStatsVO {
        @ApiModelProperty("读过数量")
        private Integer readCount;

        @ApiModelProperty("在读数量")
        private Integer readingCount;

        @ApiModelProperty("想读数量")
        private Integer wantCount;

        @ApiModelProperty("评价数量")
        private Integer reviewCount;

        @ApiModelProperty("平均评分")
        private Double averageRating;

        @ApiModelProperty("最爱图书")
        private List<FavoriteItemVO> favoriteBooks;

        @ApiModelProperty("最爱作者")
        private List<FavoriteItemVO> favoriteAuthors;

        @ApiModelProperty("最爱分类")
        private List<FavoriteItemVO> favoriteCategories;
    }

    /**
     * 电影统计VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FilmStatsVO {
        @ApiModelProperty("看过数量")
        private Integer watchedCount;

        @ApiModelProperty("在看数量")
        private Integer watchingCount;

        @ApiModelProperty("想看数量")
        private Integer wantCount;

        @ApiModelProperty("评价数量")
        private Integer reviewCount;

        @ApiModelProperty("平均评分")
        private Double averageRating;

        @ApiModelProperty("最爱电影")
        private List<FavoriteItemVO> favoriteFilms;

        @ApiModelProperty("最爱导演")
        private List<FavoriteItemVO> favoriteDirectors;

        @ApiModelProperty("最爱演员")
        private List<FavoriteItemVO> favoriteActors;

        @ApiModelProperty("最爱分类")
        private List<FavoriteItemVO> favoriteCategories;
    }

    /**
     * 音乐统计VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MusicStatsVO {
        @ApiModelProperty("听过数量")
        private Integer listenedCount;

        @ApiModelProperty("在听数量")
        private Integer listeningCount;

        @ApiModelProperty("想听数量")
        private Integer wantCount;

        @ApiModelProperty("评价数量")
        private Integer reviewCount;

        @ApiModelProperty("平均评分")
        private Double averageRating;

        @ApiModelProperty("最爱音乐")
        private List<FavoriteItemVO> favoriteMusics;

        @ApiModelProperty("最爱歌手")
        private List<FavoriteItemVO> favoriteSingers;

        @ApiModelProperty("最爱专辑")
        private List<FavoriteItemVO> favoriteAlbums;

        @ApiModelProperty("最爱分类")
        private List<FavoriteItemVO> favoriteCategories;
    }

    /**
     * 最爱项目VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FavoriteItemVO {
        @ApiModelProperty("ID")
        private Long id;

        @ApiModelProperty("名称")
        private String name;

        @ApiModelProperty("数量")
        private Integer count;

        @ApiModelProperty("封面")
        private String cover;
    }

    /**
     * 总览VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewVO {
        @ApiModelProperty("总作品数")
        private Integer totalWorks;

        @ApiModelProperty("总评价数")
        private Integer totalReviews;

        @ApiModelProperty("总评分")
        private Double totalRating;

        @ApiModelProperty("活跃天数")
        private Integer activeDays;

        @ApiModelProperty("每日分布")
        private Map<String, Integer> dailyDistribution;

        @ApiModelProperty("类型分布")
        private Map<String, Integer> typeDistribution;

        @ApiModelProperty("总结语")
        private String conclusion;
    }
}