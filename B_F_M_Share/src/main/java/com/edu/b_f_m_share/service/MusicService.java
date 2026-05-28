package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.MusicVO;

import java.util.List;
import java.util.Map;

/**
 * 音乐服务接口
 */
public interface MusicService {

    /**
     * 获取音乐榜单
     */
    List<MusicVO> getMusicChart(Long userId, String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 获取音乐榜单总数
     */
    Long getMusicChartTotal(String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 根据分类获取音乐列表
     */
    List<MusicVO> getMusicByCategory(String category, PageQueryDTO pageQueryDTO);

    /**
     * 根据分类获取音乐总数
     */
    Long getMusicByCategoryTotal(String category);

    /**
     * 获取音乐详情
     */
    MusicVO getMusicDetail(Long userId, Long musicId);

    /**
     * 更新用户音乐状态
     */
    void updateUserMusicStatus(Long userId, Long musicId, Integer status);

    /**
     * 获取用户音乐状态
     */
    Integer getUserMusicStatus(Long userId, Long musicId);

    /**
     * 获取用户状态音乐列表
     */
    List<MusicVO> getUserMusicListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户状态音乐数量
     */
    Long getUserMusicCountByStatus(Long userId, Integer status);

    /**
     * 获取音乐统计数据
     */
    Map<String, Object> getMusicStats(Long musicId);

    /**
     * 更新音乐评论数
     * @param musicId 音乐ID
     * @param delta 变化量
     */
    void updateMusicCommentCount(Long musicId, int delta);

    /**
     * 更新音乐平均评分
     * @param musicId 音乐ID
     */
    void updateMusicAverageScore(Long musicId);

    // ========== 管理员接口 ==========

    /**
     * 分页查询音乐列表（管理员）
     */
    Map<String, Object> getMusicListAdmin(PageQueryDTO pageQueryDTO);

    /**
     * 新增音乐
     */
    void saveMusic(MusicVO musicVO);

    /**
     * 更新音乐
     */
    void updateMusic(MusicVO musicVO);

    /**
     * 删除音乐
     */
    void deleteMusic(Long id);

    /**
     * 获取推荐音乐
     */
    List<MusicVO> getRecommendMusics(Long userId);
}