package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Like;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.entity.UserCollection;
import com.edu.b_f_m_share.vo.MomentSimpleVO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MomentMapper {

    /**
     * 插入动态
     */
    int insert(Moment moment);

    /**
     * 根据ID查询动态
     */
    Moment getById(@Param("id") Long id);

    /**
     * 查询动态列表（首页）- 根据可见性过滤
     */
    List<Moment> getMomentList(@Param("userId") Long userId,
                               @Param("visibility") Integer visibility,
                               @Param("offset") Integer offset,
                               @Param("limit") Integer limit,
                               @Param("orderBy") String orderBy);

    /**
     * 获取动态总数
     */
    Long getMomentTotal(@Param("userId") Long userId,
                        @Param("visibility") Integer visibility);

    /**
     * 查询好友动态列表
     */
    List<Moment> getFriendMoments(@Param("userId") Long userId,
                                  @Param("offset") Integer offset,
                                  @Param("limit") Integer limit,
                                  @Param("orderBy") String orderBy);

    /**
     * 获取好友动态总数
     */
    Long getFriendMomentsTotal(@Param("userId") Long userId);

    /**
     * 查询仅自己可见的动态
     */
    List<Moment> getPrivateMoments(@Param("userId") Long userId,
                                   @Param("offset") Integer offset,
                                   @Param("limit") Integer limit,
                                   @Param("orderBy") String orderBy);

    /**
     * 获取仅自己可见的动态总数
     */
    Long getPrivateMomentsTotal(@Param("userId") Long userId);

    /**
     * 获取用户发布的动态列表
     */
    List<Moment> getUserMoments(@Param("currentUserId") Long currentUserId,
                                @Param("targetUserId") Long targetUserId,
                                @Param("visibility") Integer visibility,
                                @Param("offset") Integer offset,
                                @Param("limit") Integer limit,
                                @Param("orderBy") String orderBy);

    /**
     * 获取用户发布的动态总数
     */
    Long getUserMomentsTotal(@Param("currentUserId") Long currentUserId,
                             @Param("targetUserId") Long targetUserId,
                             @Param("visibility") Integer visibility);

    /**
     * 获取我点赞的动态ID列表
     */
    List<Long> getMyLikedMomentIds(@Param("userId") Long userId,
                                   @Param("offset") Integer offset,
                                   @Param("limit") Integer limit);

    /**
     * 获取我点赞的动态总数
     */
    Long getMyLikedMomentsTotal(@Param("userId") Long userId);

    /**
     * 获取我收藏的动态ID列表
     */
    List<Long> getMyCollectedMomentIds(@Param("userId") Long userId,
                                       @Param("offset") Integer offset,
                                       @Param("limit") Integer limit);

    /**
     * 获取我收藏的动态总数
     */
    Long getMyCollectedMomentsTotal(@Param("userId") Long userId);

    /**
     * 获取我评论过的动态ID列表
     */
    List<Long> getMyCommentedMomentIds(@Param("userId") Long userId,
                                       @Param("offset") Integer offset,
                                       @Param("limit") Integer limit);

    /**
     * 获取我评论过的动态总数
     */
    Long getMyCommentedMomentsTotal(@Param("userId") Long userId);

    /**
     * 批量查询动态详情
     */
    List<Moment> getMomentListByIds(@Param("ids") List<Long> ids);

    /**
     * 删除动态（逻辑删除）
     */
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 更新动态可见性
     */
    int updateVisibility(@Param("id") Long id,
                         @Param("userId") Long userId,
                         @Param("visibility") Integer visibility);

    /**
     * 更新动态点赞数
     */
    int updateLikeCount(@Param("momentId") Long momentId,
                        @Param("likeCount") Integer likeCount);
    /**
        * 获取动态的收藏数
     * @param momentId 动态ID
     * @return 收藏数
     */
    int getCollectCount(@Param("momentId") Long momentId);

    /**
     * 批量获取动态的收藏数
     * @param momentIds 动态ID列表
     * @return 包含momentId和collectCount的Map列表
     */
    @MapKey("momentId")
    List<Map<String, Object>> getCollectCountBatch(@Param("list") List<Long> momentIds);
    /**
     * 更新动态收藏数
     */
    int updateCollectCount(@Param("momentId") Long momentId,
                           @Param("collectCount") Integer collectCount);

    // ====================== 新增的评论数相关方法 ======================

    /**
     * 增加动态评论数（原子操作）
     * 当有新评论发布时调用
     *
     * @param momentId 动态ID
     * @return 影响行数
     */
    int incrementCommentCount(@Param("momentId") Long momentId);

    /**
     * 减少动态评论数（原子操作）
     * 当评论被删除时调用
     *
     * @param momentId 动态ID
     * @return 影响行数
     */
    int decrementCommentCount(@Param("momentId") Long momentId);

    /**
     * 更新动态评论数（直接设置）
     * 用于数据同步或修复时使用
     *
     * @param momentId 动态ID
     * @param commentCount 新的评论数
     * @return 影响行数
     */
    int updateCommentCount(@Param("momentId") Long momentId,
                           @Param("commentCount") Integer commentCount);

    /**
     * 批量获取动态评论数
     * 用于批量查询时一次性获取多个动态的评论数
     * 返回Map列表，包含momentId和commentCount字段
     */
    @MapKey("momentId") // 添加这个注解，rating是分组字段
    List<Map<String, Object>> getCommentCountBatch(@Param("list") List<Long> momentIds);

    /**
     * 根据关键词搜索动态
     */
    List<MomentSimpleVO> searchMoments(@Param("keyword") String keyword,
                                       @Param("userId") Long userId,
                                       @Param("offset") int offset,
                                       @Param("limit") int limit);

    /**
     * 统计动态搜索结果数量
     */
    Long countSearchMoments(@Param("keyword") String keyword);

    // ====================== 点赞记录相关 ======================

    /**
     * 插入点赞记录
     */
    int insertLike(Like like);

    /**
     * 删除点赞记录（逻辑删除）
     */
    int deleteLike(@Param("userId") Long userId,
                   @Param("momentId") Long momentId);

    /**
     * 检查是否已点赞
     */
    int checkUserLiked(@Param("userId") Long userId,
                       @Param("momentId") Long momentId);

    // ====================== 收藏记录相关 ======================

    /**
     * 插入收藏记录
     */
    int insertCollection(UserCollection collection);

    /**
     * 删除收藏记录（逻辑删除）
     */
    int deleteCollection(@Param("userId") Long userId,
                         @Param("momentId") Long momentId);

    /**
     * 检查是否已收藏
     */
    int checkUserCollected(@Param("userId") Long userId,
                           @Param("momentId") Long momentId);

    /**
     * 获取动态搜索建议
     */
    List<String> selectSuggestionsByKeyword(@Param("keyword") String keyword,
                                            @Param("limit") int limit);

    /**
     * 获取用户的好友ID列表（用于调试）
     */

    List<Long> getFriendIds(@Param("userId") Long userId);
}