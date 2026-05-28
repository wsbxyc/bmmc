package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.FriendRequest;
import com.edu.b_f_m_share.entity.Friendship;
import com.edu.b_f_m_share.vo.FriendRequestVO;
import com.edu.b_f_m_share.vo.FriendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 好友数据访问层接口
 */
@Mapper
public interface FriendMapper {

    // ====================== 好友关系相关 ======================

    /**
     * 添加好友关系
     */
    void insertFriendship(Friendship friendship);

    /**
     * 批量添加好友关系（双向）
     */
    void insertFriendshipBatch(@Param("userId") Long userId,
                               @Param("friendId") Long friendId,
                               @Param("status") Integer status,
                               @Param("now") LocalDateTime now);

    /**
     * 根据用户ID和好友ID查询好友关系
     */
    Friendship selectFriendship(@Param("userId") Long userId,
                                @Param("friendId") Long friendId);

    /**
     * 查询好友列表
     */
    List<FriendVO> selectFriendList(@Param("userId") Long userId,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    /**
     * 查询好友列表总数
     */
    Long countFriendList(@Param("userId") Long userId);

    /**
     * 查询黑名单列表
     */
    List<FriendVO> selectBlockList(@Param("userId") Long userId,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 查询黑名单列表总数
     */
    Long countBlockList(@Param("userId") Long userId);

    /**
     * 查询好友详情
     */
    FriendVO selectFriendDetail(@Param("userId") Long userId,
                                @Param("friendId") Long friendId);

    /**
     * 删除好友关系
     */
    void deleteFriendship(@Param("userId") Long userId,
                          @Param("friendId") Long friendId);

    /**
     * 批量删除好友关系（双向）
     */
    void deleteFriendshipBatch(@Param("userId") Long userId,
                               @Param("friendId") Long friendId,
                               @Param("now") LocalDateTime now);

    /**
     * 更新好友备注
     */
    void updateFriendRemark(@Param("userId") Long userId,
                            @Param("friendId") Long friendId,
                            @Param("remark") String remark,
                            @Param("now") LocalDateTime now);

    /**
     * 更新好友状态（拉黑/取消拉黑）
     */
    void updateFriendStatus(@Param("userId") Long userId,
                            @Param("friendId") Long friendId,
                            @Param("status") Integer status,
                            @Param("now") LocalDateTime now);

    /**
     * 检查是否是好友
     */
    int checkIsFriend(@Param("userId") Long userId,
                      @Param("friendId") Long friendId);

    /**
     * 获取好友ID列表
     */
    List<Long> selectFriendIds(@Param("userId") Long userId);


    // ====================== 好友请求相关 ======================

    /**
     * 插入好友请求
     */
    void insertFriendRequest(FriendRequest friendRequest);

    /**
     * 根据ID查询好友请求
     */
    FriendRequest selectFriendRequestById(@Param("id") Long id);

    /**
     * 查询是否存在待处理的请求
     */
    int selectPendingRequest(@Param("fromUserId") Long fromUserId,
                             @Param("toUserId") Long toUserId);

    /**
     * 查询收到的好友请求列表
     */
    List<FriendRequestVO> selectReceivedRequests(@Param("userId") Long userId,
                                                 @Param("offset") int offset,
                                                 @Param("limit") int limit);

    /**
     * 查询收到的好友请求总数
     */
    Long countReceivedRequests(@Param("userId") Long userId);

    /**
     * 查询发送的好友请求列表
     */
    List<FriendRequestVO> selectSentRequests(@Param("userId") Long userId,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /**
     * 查询发送的好友请求总数
     */
    Long countSentRequests(@Param("userId") Long userId);

    /**
     * 更新好友请求状态
     */
    void updateFriendRequestStatus(@Param("id") Long id,
                                   @Param("status") Integer status,
                                   @Param("handleTime") LocalDateTime handleTime);

    /**
     * 标记好友请求为已读
     */
    void markRequestsAsRead(@Param("userId") Long userId,
                            @Param("now") LocalDateTime now);

    /**
     * 获取未读好友请求数量
     */
    Long selectUnreadRequestCount(@Param("userId") Long userId);

    /**
     * 删除好友请求
     */
    void deleteFriendRequest(@Param("id") Long id,
                             @Param("now") LocalDateTime now);
}