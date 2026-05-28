package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.FilmVO;

import java.util.List;
import java.util.Map;

/**
 * 电影服务接口
 */
public interface FilmService {

    /**
     * 获取电影榜单
     */
    List<FilmVO> getFilmChart(Long userId, String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 获取电影榜单总数
     */
    Long getFilmChartTotal(String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 获取电影详情
     */
    FilmVO getFilmDetail(Long userId, Long filmId);

    /**
     * 按分类查找电影
     */
    List<FilmVO> getFilmsByCategory(Long userId, String category, PageQueryDTO pageQueryDTO);

    /**
     * 按分类查找电影总数
     */
    Long getFilmsCountByCategory(String category, PageQueryDTO pageQueryDTO);

    /**
     * 更新用户电影状态
     */
    void updateUserFilmStatus(Long userId, Long filmId, Integer status);

    /**
     * 获取用户电影状态
     */
    Integer getUserFilmStatus(Long userId, Long filmId);

    /**
     * 获取用户状态电影列表
     */
    List<FilmVO> getUserFilmListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户状态电影数量
     */
    Long getUserFilmCountByStatus(Long userId, Integer status);

    /**
     * 获取电影统计数据
     */
    Map<String, Object> getFilmStats(Long filmId);

    /**
     * 更新电影评论数
     * @param filmId 电影ID
     * @param delta 变化量
     */
    void updateFilmCommentCount(Long filmId, int delta);

    /**
     * 更新电影平均评分
     * @param filmId 电影ID
     */
    void updateFilmAverageScore(Long filmId);

    // ========== 管理员接口 ==========

    /**
     * 分页查询电影列表（管理员）
     */
    Map<String, Object> getFilmListAdmin(PageQueryDTO pageQueryDTO);

    /**
     * 新增电影
     */
    void saveFilm(FilmVO filmVO);

    /**
     * 更新电影
     */
    void updateFilm(FilmVO filmVO);

    /**
     * 删除电影
     */
    void deleteFilm(Long id);

    /**
     * 获取推荐电影
     */
    List<FilmVO> getRecommendFilms(Long userId);
}