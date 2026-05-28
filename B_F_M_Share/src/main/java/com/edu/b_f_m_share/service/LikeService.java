package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.vo.LikeVO;

import java.util.List;

/**
 * 点赞服务接口
 */
public interface LikeService {

    /**
     * 点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型：0-动态，1-评论
     */
    void like(Long userId, Long targetId, Integer targetType);

    /**
     * 取消点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型：0-动态，1-评论
     */
    void unlike(Long userId, Long targetId, Integer targetType);

    /**
     * 检查用户是否已点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return true-已点赞，false-未点赞
     */
    Boolean checkUserLiked(Long userId, Long targetId, Integer targetType);

    /**
     * 获取目标的点赞数
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 点赞数
     */
    Integer getLikeCount(Long targetId, Integer targetType);

    /**
     * 批量检查用户是否点赞（用于列表展示）
     * @param userId 用户ID
     * @param targetIds 目标ID列表
     * @param targetType 目标类型
     * @return 已点赞的目标ID集合
     */
    List<Long> batchCheckUserLiked(Long userId, List<Long> targetIds, Integer targetType);
    /**
     * 获取用户点赞的目标ID列表
     * @param userId 用户ID
     * @param targetType 目标类型（0-动态，1-评论）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 目标ID列表
     */
    List<Long> getUserLikedTargetIds(Long userId, Integer targetType, int pageNum, int pageSize);

    /**
     * 获取用户点赞的目标总数
     * @param userId 用户ID
     * @param targetType 目标类型
     * @return 总数
     */
    Long getUserLikedTotal(Long userId, Integer targetType);
}