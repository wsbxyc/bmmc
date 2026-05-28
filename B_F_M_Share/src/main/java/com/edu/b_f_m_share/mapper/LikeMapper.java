package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Like;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LikeMapper {

    /**
     * 插入点赞记录
     */
    int insert(Like like);

    /**
     * 取消点赞（逻辑删除）
     */
    int delete(@Param("userId") Long userId,
               @Param("targetId") Long targetId,
               @Param("targetType") Integer targetType);

    /**
     * 检查用户是否已点赞
     */
    int checkUserLiked(@Param("userId") Long userId,
                       @Param("targetId") Long targetId,
                       @Param("targetType") Integer targetType);

    /**
     * 获取目标的点赞数
     */
    int getLikeCount(@Param("targetId") Long targetId,
                     @Param("targetType") Integer targetType);

    /**
     * 获取用户点赞的动态ID列表
     */
    List<Long> getUserLikedMomentIds(@Param("userId") Long userId,
                                     @Param("offset") Integer offset,
                                     @Param("limit") Integer limit);

    /**
     * 获取用户点赞的动态总数
     */
    Long getUserLikedMomentsTotal(@Param("userId") Long userId);

    /**
     * 获取用户点赞的评论ID列表
     */
    List<Long> getUserLikedCommentIds(@Param("userId") Long userId,
                                      @Param("offset") Integer offset,
                                      @Param("limit") Integer limit);

    /**
     * 获取用户点赞的评论总数
     */
    Long getUserLikedCommentsTotal(@Param("userId") Long userId);

    /**
     * 批量检查用户是否点赞（用于列表展示）
     */
    List<Long> batchCheckUserLiked(@Param("userId") Long userId,
                                   @Param("targetIds") List<Long> targetIds,
                                   @Param("targetType") Integer targetType);
    /**
     * 获取用户点赞的目标ID列表
     * @param userId 用户ID
     * @param targetType 目标类型（0-动态，1-评论）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 目标ID列表
     */
    List<Long> getUserLikedTargetIds(@Param("userId") Long userId,
                                     @Param("targetType") Integer targetType,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    /**
     * 获取用户点赞的目标总数
     * @param userId 用户ID
     * @param targetType 目标类型
     * @return 总数
     */
    Long getUserLikedTotal(@Param("userId") Long userId,
                           @Param("targetType") Integer targetType);
}