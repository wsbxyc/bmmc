package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.FriendConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.FriendRequest;
import com.edu.b_f_m_share.entity.Friendship;
import com.edu.b_f_m_share.mapper.FriendMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.FriendService;
import com.edu.b_f_m_share.vo.FriendRequestVO;
import com.edu.b_f_m_share.vo.FriendVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 好友服务实现类
 */
@Slf4j
@Service
public class FriendServiceImpl implements FriendService {

    @Autowired
    private FriendMapper friendMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    @Transactional
    public void sendFriendRequest(Long fromUserId, Long toUserId, String message) {
        log.info(FriendConstant.SEND_REQUEST_LOG, fromUserId, toUserId, message);

        // 校验不能添加自己为好友
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException(FriendConstant.CANNOT_ADD_SELF);
        }

        // 检查对方用户是否存在
        if (userMapper.getById(toUserId) == null) {
            throw new RuntimeException(FriendConstant.USER_NOT_EXIST);
        }

        // 检查是否已是好友
        int isFriend = friendMapper.checkIsFriend(fromUserId, toUserId);
        if (isFriend > 0) {
            throw new RuntimeException(FriendConstant.ALREADY_FRIENDS);
        }

        // 检查是否已有待处理的请求
        int pendingCount = friendMapper.selectPendingRequest(fromUserId, toUserId);
        if (pendingCount > 0) {
            throw new RuntimeException(FriendConstant.REQUEST_ALREADY_EXISTS);
        }

        // 创建好友请求
        FriendRequest friendRequest = new FriendRequest();
        friendRequest.setFromUserId(fromUserId);
        friendRequest.setToUserId(toUserId);
        friendRequest.setMessage(message);
        friendRequest.setStatus(FriendConstant.REQUEST_STATUS_PENDING);
        friendRequest.setIsRead(0);
        friendRequest.setCreateTime(LocalDateTime.now());

        friendMapper.insertFriendRequest(friendRequest);
        log.info("好友请求发送成功，请求ID：{}", friendRequest.getId());
    }

    @Override
    @Transactional
    public void handleFriendRequest(Long userId, Long requestId, Integer status) {
        log.info(FriendConstant.HANDLE_REQUEST_LOG, userId, requestId, status);

        // 查询请求是否存在
        FriendRequest request = friendMapper.selectFriendRequestById(requestId);
        if (request == null) {
            throw new RuntimeException(FriendConstant.REQUEST_NOT_EXIST);
        }

        // 校验权限（只有接收方可以处理）
        if (!request.getToUserId().equals(userId)) {
            throw new RuntimeException(FriendConstant.NO_PERMISSION);
        }

        // 校验请求状态（只能处理待处理的请求）
        if (request.getStatus() != FriendConstant.REQUEST_STATUS_PENDING) {
            throw new RuntimeException("该请求已被处理");
        }

        LocalDateTime now = LocalDateTime.now();

        // 更新请求状态
        friendMapper.updateFriendRequestStatus(requestId, status, now);

        // 如果同意请求，添加好友关系
        if (status == FriendConstant.REQUEST_STATUS_ACCEPTED) {
            // 批量添加双向好友关系
            friendMapper.insertFriendshipBatch(
                    request.getFromUserId(),
                    request.getToUserId(),
                    FriendConstant.FRIEND_STATUS_CONFIRMED,
                    now
            );
            log.info("添加好友关系成功：{} 和 {}", request.getFromUserId(), request.getToUserId());
        }
    }

    @Override
    public List<FriendRequestVO> getReceivedRequests(Long userId, PageQueryDTO pageQueryDTO) {
        log.info(FriendConstant.GET_RECEIVED_LOG, userId);

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        List<FriendRequestVO> requestList = friendMapper.selectReceivedRequests(userId, offset, limit);

        // 设置状态描述
        requestList.forEach(request -> {
            request.setStatusDesc(getRequestStatusDesc(request.getStatus()));
        });

        return requestList;
    }

    @Override
    public Long countReceivedRequests(Long userId) {
        log.info("统计收到的好友请求总数，用户ID：{}", userId);
        return friendMapper.countReceivedRequests(userId);
    }

    @Override
    public List<FriendRequestVO> getSentRequests(Long userId, PageQueryDTO pageQueryDTO) {
        log.info(FriendConstant.GET_SENT_LOG, userId);

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        List<FriendRequestVO> requestList = friendMapper.selectSentRequests(userId, offset, limit);

        // 设置状态描述
        requestList.forEach(request -> {
            request.setStatusDesc(getRequestStatusDesc(request.getStatus()));
        });

        return requestList;
    }

    @Override
    public Long countSentRequests(Long userId) {
        log.info("统计发送的好友请求总数，用户ID：{}", userId);
        return friendMapper.countSentRequests(userId);
    }

    @Override
    public List<FriendVO> getFriendList(Long userId, PageQueryDTO pageQueryDTO) {
        log.info(FriendConstant.GET_FRIEND_LIST_LOG, userId);

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        List<FriendVO> friendList = friendMapper.selectFriendList(userId, offset, limit);

        // 设置在线状态
        friendList.forEach(friend -> {
            boolean isOnline = checkUserOnline(friend.getId());
            friend.setIsOnline(isOnline);
            friend.setOnlineStatus(isOnline ? "在线" : "离线");
        });

        return friendList;
    }

    @Override
    public Long countFriendList(Long userId) {
        log.info("统计好友列表总数，用户ID：{}", userId);
        return friendMapper.countFriendList(userId);
    }

    @Override
    public List<FriendVO> getBlockList(Long userId, PageQueryDTO pageQueryDTO) {
        log.info("获取黑名单列表，用户ID：{}", userId);

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        return friendMapper.selectBlockList(userId, offset, limit);
    }

    @Override
    public Long countBlockList(Long userId) {
        log.info("统计黑名单列表总数，用户ID：{}", userId);
        return friendMapper.countBlockList(userId);
    }

    @Override
    @Transactional
    public void deleteFriend(Long userId, Long friendId) {
        log.info(FriendConstant.DELETE_FRIEND_LOG, userId, friendId);

        LocalDateTime now = LocalDateTime.now();

        // 批量删除双向好友关系
        friendMapper.deleteFriendshipBatch(userId, friendId, now);
        log.info("好友删除成功");
    }

    @Override
    @Transactional
    public void blockFriend(Long userId, Long friendId, Boolean block) {
        log.info(FriendConstant.BLOCK_FRIEND_LOG, userId, friendId, block);

        LocalDateTime now = LocalDateTime.now();
        // 如果是拉黑操作，状态设为 2 (FRIEND_STATUS_BLOCKED)
        // 如果是取消拉黑，状态设为 1 (FRIEND_STATUS_CONFIRMED)
        Integer status = block ? 2 : 1;

        // 更新好友状态（只更新当前用户对好友的拉黑状态，不影响好友对自己的关系）
        friendMapper.updateFriendStatus(userId, friendId, status, now);
        log.info("好友状态更新成功：{}", block ? "已拉黑" : "已取消拉黑");
    }

    @Override
    @Transactional
    public void setFriendRemark(Long userId, Long friendId, String remark) {
        log.info(FriendConstant.SET_REMARK_LOG, userId, friendId, remark);

        LocalDateTime now = LocalDateTime.now();
        friendMapper.updateFriendRemark(userId, friendId, remark, now);
        log.info("备注设置成功");
    }

    @Override
    public FriendVO getFriendDetail(Long userId, Long friendId) {
        log.info(FriendConstant.GET_FRIEND_DETAIL_LOG, userId, friendId);

        FriendVO friendDetail = friendMapper.selectFriendDetail(userId, friendId);

        if (friendDetail == null) {
            throw new RuntimeException(FriendConstant.FRIEND_NOT_EXIST);
        }

        // 设置在线状态
        boolean isOnline = checkUserOnline(friendId);
        friendDetail.setIsOnline(isOnline);
        friendDetail.setOnlineStatus(isOnline ? "在线" : "离线");

        return friendDetail;
    }

    @Override
    public boolean checkIsFriend(Long userId, Long targetUserId) {
        log.info(FriendConstant.CHECK_FRIEND_LOG, userId, targetUserId);

        int count = friendMapper.checkIsFriend(userId, targetUserId);
        return count > 0;
    }

    @Override
    public Long getUnreadFriendRequestCount(Long userId) {
        log.info("获取好友申请未读数，用户ID：{}", userId);
        return friendMapper.selectUnreadRequestCount(userId);
    }

    @Override
    @Transactional
    public void markFriendRequestsAsRead(Long userId) {
        log.info("标记好友申请为已读，用户ID：{}", userId);

        LocalDateTime now = LocalDateTime.now();
        friendMapper.markRequestsAsRead(userId, now);
        log.info("好友请求已标记为已读");
    }

    /**
     * 获取请求状态描述
     */
    private String getRequestStatusDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待处理";
            case 1: return "已同意";
            case 2: return "已拒绝";
            case 3: return "已忽略";
            default: return "未知";
        }
    }

    /**
     * 检查用户是否在线
     */
    private boolean checkUserOnline(Long userId) {
        String onlineKey = RedisConstant.USER_ONLINE_PREFIX + userId;
        String value = redisTemplate.opsForValue().get(onlineKey);
        return value != null && "1".equals(value);
    }
}