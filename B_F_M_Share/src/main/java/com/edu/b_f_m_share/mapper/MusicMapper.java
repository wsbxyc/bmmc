package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Music;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 音乐数据访问层接口
 */
@Mapper
public interface MusicMapper {

    // ========== 基础CRUD ==========

    /**
     * 根据ID查询音乐
     */
    Music getById(@Param("id") Long id);

    /**
     * 查询所有音乐（用于管理后台）
     */
    List<Music> getAllMusic();

    /**
     * 插入音乐
     */
    void insert(Music music);

    /**
     * 更新音乐信息
     */
    void update(Music music);

    /**
     * 逻辑删除音乐
     */
    void delete(@Param("id") Long id);


    // ========== 榜单查询 ==========

    /**
     * 获取音乐榜单列表
     * @param chartType 榜单类型：hot-热歌榜，soar-飙升榜，new-新歌榜
     * @param offset 偏移量
     * @param limit 每页条数
     */
    List<Music> getMusicChart(@Param("chartType") String chartType,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /**
     * 获取音乐榜单总数
     * @param chartType 榜单类型
     */
    Long getMusicChartTotal(@Param("chartType") String chartType);


    /**
     * 根据分类查询音乐列表
     * @param category 分类名称
     * @param offset 偏移量
     * @param limit 每页条数
     */
    List<Music> getMusicByCategory(@Param("category") String category,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 根据分类查询音乐总数
     * @param category 分类名称
     */
    Long getMusicCountByCategory(@Param("category") String category);


//    // ========== 搜索相关 ==========

    // ========== 用户音乐状态 ==========

    /**
     * 查询用户对音乐的状态
     * @param userId 用户ID
     * @param musicId 音乐ID
     * @return 状态：1-想听，2-在听，3-听过，null-未标记
     */
    Integer getUserMusicStatus(@Param("userId") Long userId,
                               @Param("musicId") Long musicId);

    /**
     * 插入用户音乐关系
     */
    void insertUserMusic(@Param("userId") Long userId,
                        @Param("musicId") Long musicId,
                        @Param("status") Integer status);

    /**
     * 更新用户音乐关系
     */
    void updateUserMusic(@Param("userId") Long userId,
                        @Param("musicId") Long musicId,
                        @Param("status") Integer status);

    /**
     * 删除用户音乐关系
     */
    void deleteUserMusic(@Param("userId") Long userId, @Param("musicId") Long musicId);

    /**
     * 获取用户特定状态的音乐列表
     */
    List<Music> getUserMusicListByStatus(@Param("userId") Long userId, 
                                      @Param("status") Integer status, 
                                      @Param("offset") int offset, 
                                      @Param("limit") int limit);

    /**
     * 获取用户特定状态的音乐数量
     */
    Long getUserMusicCountByStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 获取特定状态的用户数量
     */
    Integer getUserCountByStatus(@Param("musicId") Long musicId, @Param("status") Integer status);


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
    Integer getCommentCount(@Param("musicId") Long musicId);

    /**
     * 获取平均评分
     */
    Double getAverageRating(@Param("musicId") Long musicId);

    /**
     * 更新评分
     */
    void updateRating(@Param("id") Long id, @Param("rating") Double rating);

    /**
     * 获取评分分布
     */
    List<Map<String, Object>> getRatingDistribution(@Param("musicId") Long musicId);

    /**
     * 分页查询所有音乐
     */
    List<Music> getMusicList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取所有音乐总数
     */
    Long getMusicTotal();

    /**
     * 随机获取推荐音乐
     */
    List<Music> getRecommendMusics(@Param("limit") int limit);
}
