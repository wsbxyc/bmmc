package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Comment;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 评论数据访问层接口
 */
@Mapper
public interface CommentMapper {

    /**
     * 插入评论
     */
    void insert(Comment comment);

    /**
     * 根据ID查询评论
     */
    Comment getById(@Param("id") Long id);

    /**
     * 更新评论
     */
    void update(Comment comment);

    /**
     * 逻辑删除评论
     */
    void delete(@Param("id") Long id);

    /**
     * 逻辑删除回复
     */
    void deleteReplies(@Param("parentId") Long parentId);

    /**
     * 获取主评论列表
     */
    List<Comment> getMainComments(@Param("targetType") Integer targetType,
                                  @Param("targetId") Long targetId,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit,
                                  @Param("orderBy") String orderBy);

    /**
     * 获取主评论总数
     */
    Long getMainCommentTotal(@Param("targetType") Integer targetType,
                             @Param("targetId") Long targetId);

    /**
     * 获取回复列表
     */
    List<Comment> getReplies(@Param("parentId") Long parentId,
                             @Param("offset") int offset,
                             @Param("limit") int limit,
                             @Param("orderBy") String orderBy);

    /**
     * 获取回复总数
     */
    Long getRepliesTotal(@Param("parentId") Long parentId);

    /**
     * 获取用户评论列表
     */
    List<Comment> getUserComments(@Param("userId") Long userId,
                                  @Param("targetType") Integer targetType,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit,
                                  @Param("orderBy") String orderBy);

    /**
     * 获取用户评论总数
     */
    Long getUserCommentsTotal(@Param("userId") Long userId,
                              @Param("targetType") Integer targetType);

    /**
     * 根据ID列表查询评论
     */
    List<Comment> getCommentListByIds(@Param("ids") List<Long> ids);

    /**
     * 更新点赞数
     */
    void updateLikeCount(@Param("id") Long id, @Param("likeCount") Integer likeCount);

    /**
     * 获取平均评分
     */
    Double getAverageRating(@Param("targetType") Integer targetType,
                            @Param("targetId") Long targetId);

    /**
     * 获取指定目标类型的所有有效评分记录，用于推荐算法
     */
    List<Comment> getAllRatingsByTargetType(@Param("targetType") Integer targetType);

    /**
     * 获取评分分布
     */
    @MapKey("rating")  // 添加这个注解，rating是分组字段
    List<Map<String, Object>> getRatingDistribution(@Param("targetType") Integer targetType,
                                                    @Param("targetId") Long targetId);


}