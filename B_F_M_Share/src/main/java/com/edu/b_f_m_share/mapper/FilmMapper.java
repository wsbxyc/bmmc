package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Film;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 电影数据访问层接口
 */
@Mapper
public interface FilmMapper {

    // ========== 基础CRUD ==========

    /**
     * 根据ID查询电影
     */
    Film getById(@Param("id") Long id);

    /**
     * 查询所有电影
     */
    List<Film> getAllFilm();

    /**
     * 插入电影
     */
    void insert(Film film);

    /**
     * 更新电影信息
     */
    void update(Film film);

    /**
     * 逻辑删除电影
     */
    void delete(@Param("id") Long id);


    // ========== 榜单查询 ==========

    /**
     * 获取电影榜单列表
     */
    List<Film> getFilmChart(@Param("chartType") String chartType,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    /**
     * 获取电影榜单总数
     */
    Long getFilmChartTotal(@Param("chartType") String chartType);


    // ========== 分类查询 ==========

    /**
     * 按分类查找电影
     */
    List<Film> getFilmsByCategory(@Param("category") String category,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    /**
     * 按分类查找电影总数
     */
    Long getFilmsCountByCategory(@Param("category") String category);

    // ========== 用户电影状态 ==========

    /**
     * 查询用户对电影的状态
     */
    Integer getUserFilmStatus(@Param("userId") Long userId,
                              @Param("filmId") Long filmId);

    /**
     * 插入用户电影关系
     */
    void insertUserFilm(@Param("userId") Long userId,
                        @Param("filmId") Long filmId,
                        @Param("status") Integer status);

    /**
     * 更新用户电影关系
     */
    void updateUserFilm(@Param("userId") Long userId,
                        @Param("filmId") Long filmId,
                        @Param("status") Integer status);

    /**
     * 删除用户电影关系
     */
    void deleteUserFilm(@Param("userId") Long userId, @Param("filmId") Long filmId);

    /**
     * 获取用户特定状态的电影列表
     */
    List<Film> getUserFilmListByStatus(@Param("userId") Long userId, 
                                      @Param("status") Integer status, 
                                      @Param("offset") int offset, 
                                      @Param("limit") int limit);

    /**
     * 获取用户特定状态的电影数量
     */
    Long getUserFilmCountByStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 获取特定状态的用户数量
     */
    Integer getUserCountByStatus(@Param("filmId") Long filmId, @Param("status") Integer status);


    // ========== 评论与评分 ==========

    /**
     * 增加评论数
     */
    void incrementCommentCount(@Param("id") Long id);

    /**
     * 减少评论数
     */
    void decrementCommentCount(@Param("id") Long id);

    /**
     * 获取评论数
     */
    Integer getCommentCount(@Param("filmId") Long filmId);

    /**
     * 获取平均评分
     */
    Double getAverageRating(@Param("filmId") Long filmId);

    /**
     * 更新评分
     */
    void updateRating(@Param("id") Long id, @Param("rating") Double rating);

    /**
     * 获取评分分布
     */
    List<Map<String, Object>> getRatingDistribution(@Param("filmId") Long filmId);

    /**
     * 分页查询所有电影
     */
    List<Film> getFilmList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取所有电影总数
     */
    Long getFilmTotal();

    /**
     * 随机获取推荐电影
     */
    List<Film> getRecommendFilms(@Param("limit") int limit);
}
