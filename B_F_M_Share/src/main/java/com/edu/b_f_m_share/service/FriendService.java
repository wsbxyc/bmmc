package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.FriendRequestVO;
import com.edu.b_f_m_share.vo.FriendVO;

import java.util.List;

/**
 * 好友服务接口
 */
public interface FriendService {

    /**
     * 发送好友请求
     * @param fromUserId 发送方用户ID
     * @param toUserId 接收方用户ID
     * @param message 申请留言
     */
    void sendFriendRequest(Long fromUserId, Long toUserId, String message);

    /**
     * 处理好友请求
     * @param userId 当前用户ID（接收方）
     * @param requestId 请求ID
     * @param status 处理状态：1-同意，2-拒绝
     */
    void handleFriendRequest(Long userId, Long requestId, Integer status);

    /**
     * 获取收到的好友请求列表
     * @param userId 当前用户ID
     * @param pageQueryDTO 分页参数
     * @return 好友请求列表
     */
    List<FriendRequestVO> getReceivedRequests(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 统计收到的好友请求总数
     * @param userId 当前用户ID
     * @return 总数
     */
    Long countReceivedRequests(Long userId);

    /**
     * 获取发送的好友请求列表
     * @param userId 当前用户ID
     * @param pageQueryDTO 分页参数
     * @return 好友请求列表
     */
    List<FriendRequestVO> getSentRequests(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 统计发送的好友请求总数
     * @param userId 当前用户ID
     * @return 总数
     */
    Long countSentRequests(Long userId);

    /**
     * 获取好友列表
     * @param userId 当前用户ID
     * @param pageQueryDTO 分页参数
     * @return 好友列表
     */
    List<FriendVO> getFriendList(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 统计好友列表总数
     * @param userId 当前用户ID
     * @return 总数
     */
    Long countFriendList(Long userId);

    /**
     * 获取黑名单列表
     * @param userId 当前用户ID
     * @param pageQueryDTO 分页参数
     * @return 黑名单列表
     */
    List<FriendVO> getBlockList(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 统计黑名单列表总数
     * @param userId 当前用户ID
     * @return 总数
     */
    Long countBlockList(Long userId);

    /**
     * 删除好友
     * @param userId 当前用户ID
     * @param friendId 好友ID
     */
    void deleteFriend(Long userId, Long friendId);

    /**
     * 拉黑/取消拉黑好友
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @param block true-拉黑，false-取消拉黑
     */
    void blockFriend(Long userId, Long friendId, Boolean block);

    /**
     * 设置好友备注
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @param remark 备注名称
     */
    void setFriendRemark(Long userId, Long friendId, String remark);

    /**
     * 获取好友详情
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @return 好友详情
     */
    FriendVO getFriendDetail(Long userId, Long friendId);

    /**
     * 检查是否是好友
     * @param userId 当前用户ID
     * @param targetUserId 目标用户ID
     * @return 是否是好友
     */
    boolean checkIsFriend(Long userId, Long targetUserId);

    /**
     * 获取未读好友请求数量
     * @param userId 当前用户ID
     * @return 未读数量
     */
    Long getUnreadFriendRequestCount(Long userId);

    /**
     * 标记好友请求为已读
     * @param userId 当前用户ID
     */
    void markFriendRequestsAsRead(Long userId);
}