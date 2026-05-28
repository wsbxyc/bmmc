package com.edu.b_f_m_share.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 月度统计结果VO
 * 用于封装月度报告的所有统计数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyStatsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    // ========== 图书统计 ==========
    private Integer bookReadCount;
    private Integer bookReadingCount;
    private Integer bookWantCount;
    private Integer bookReviewCount;
    private Double bookAverageRating;
    private List<FavoriteItemVO> favoriteBooks;
    private List<FavoriteItemVO> favoriteAuthors;
    private List<FavoriteItemVO> favoriteBookCategories;

    // ========== 电影统计 ==========
    private Integer filmWatchedCount;
    private Integer filmWatchingCount;
    private Integer filmWantCount;
    private Integer filmReviewCount;
    private Double filmAverageRating;
    private List<FavoriteItemVO> favoriteFilms;
    private List<FavoriteItemVO> favoriteDirectors;
    private List<FavoriteItemVO> favoriteActors;
    private List<FavoriteItemVO> favoriteFilmCategories;

    // ========== 音乐统计 ==========
    private Integer musicListenedCount;
    private Integer musicListeningCount;
    private Integer musicWantCount;
    private Integer musicReviewCount;
    private Double musicAverageRating;
    private List<FavoriteItemVO> favoriteMusics;
    private List<FavoriteItemVO> favoriteSingers;
    private List<FavoriteItemVO> favoriteAlbums;
    private List<FavoriteItemVO> favoriteMusicCategories;

    // ========== 总览统计 ==========
    private Integer totalWorks;
    private Integer totalReviews;
    private Double totalAverageRating;
    private Integer activeDays;
    private Map<String, Integer> dailyDistribution;
    private Map<String, Integer> typeDistribution;
    private String conclusion;

    /**
     * 最爱项目VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FavoriteItemVO {
        private Long id;
        private String name;
        private Integer count;
        private String cover;
    }
}