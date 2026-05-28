package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.MessageConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.SendMessageDTO;
import com.edu.b_f_m_share.entity.ChatMessage;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.mapper.ChatMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.ChatService;
import com.edu.b_f_m_share.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.async.DeferredResult;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 聊天服务实现类
 */
@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatMapper chatMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 存储长轮询等待请求：key: userId, value: List<DeferredResult>
    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<DeferredResult<LongPollingResponseVO>>> waitingRequests = new ConcurrentHashMap<>();

    // 线程池用于处理超时
    private final ScheduledExecutorService timeoutChecker = Executors.newScheduledThreadPool(4);

    // 最后消息ID缓存
    private final ConcurrentHashMap<Long, Long> lastMsgIdCache = new ConcurrentHashMap<>();

    /**
     * 初始化：启动超时检查任务
     */
    @PostConstruct
    public void init() {
        // 每秒检查一次超时
        timeoutChecker.scheduleAtFixedRate(this::checkTimeouts, 1, 1, TimeUnit.SECONDS);
        log.info("长轮询超时检查器已启动");
    }

    /**
     * 销毁：关闭线程池
     */
    @PreDestroy
    public void destroy() {
        timeoutChecker.shutdown();
        try {
            if (!timeoutChecker.awaitTermination(5, TimeUnit.SECONDS)) {
                timeoutChecker.shutdownNow();
            }
        } catch (InterruptedException e) {
            timeoutChecker.shutdownNow();
        }
        log.info("长轮询超时检查器已关闭");
    }

    @Override
    @Transactional
    public ChatMessageVO sendMessage(Long userId, SendMessageDTO sendMessageDTO) {
        log.info(MessageConstant.SEND_MESSAGE_LOG, userId, sendMessageDTO.getToUserId(), sendMessageDTO.getContent());

        // 检查是否是好友关系
        int friendship = chatMapper.checkFriendship(userId, sendMessageDTO.getToUserId());
        if (friendship == 0) {
            throw new RuntimeException("不是好友关系，无法发送消息");
        }

        // 创建聊天消息实体
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setFromUserId(userId);
        chatMessage.setToUserId(sendMessageDTO.getToUserId());
        chatMessage.setContent(sendMessageDTO.getContent());
        chatMessage.setMessageType(sendMessageDTO.getMessageType() != null ? sendMessageDTO.getMessageType() : 0);
        chatMessage.setFileName(sendMessageDTO.getFileName());
        chatMessage.setFileSize(sendMessageDTO.getFileSize());
        chatMessage.setStatus(0); // 0-未读
        chatMessage.setCreateTime(LocalDateTime.now());
        chatMessage.setIsDeleted(0);

        // 保存到数据库
        chatMapper.insert(chatMessage);

        // 转换为VO
        ChatMessageVO messageVO = convertToVO(chatMessage);

        // 通知接收方的长轮询请求
        notifyNewMessage(sendMessageDTO.getToUserId(), messageVO);

        // 更新用户在线状态
        updateUserOnlineStatus(userId);

        return messageVO;
    }

    @Override
    public List<ChatMessageVO> getChatHistory(Long userId, Long friendId, PageQueryDTO pageQueryDTO) {
        log.info("获取聊天历史记录 - 用户ID：{}，好友ID：{}，页码：{}，每页条数：{}",
                userId, friendId, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        // 查询聊天记录
        List<ChatMessage> messages = chatMapper.selectChatHistory(userId, friendId, offset, limit);

        log.info("查询到 {} 条记录", messages.size());

        // 转换为VO
        List<ChatMessageVO> result = messages.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 【重要】移除自动标记已读的逻辑，标记已读应该由前端在用户真正看到消息时调用
        // chatMapper.updateMessagesToRead(userId, friendId);

        return result;
    }

    /**
     * 获取聊天历史记录总数
     */
    public Long countChatHistory(Long userId, Long friendId) {
        return chatMapper.countChatHistory(userId, friendId);
    }

    @Override
    public List<ChatListVO> getChatList(Long userId) {
        log.info(MessageConstant.GET_CHAT_LIST_LOG, userId);

        // 查询最近联系人列表
        List<ChatListVO> chatList = chatMapper.selectRecentChats(userId);

        // 补充在线状态和格式化时间
        chatList.forEach(item -> {
            // 检查是否在线
            boolean isOnline = checkUserOnline(item.getFriendId());
            item.setIsOnline(isOnline);
            item.setOnlineStatus(isOnline ? MessageConstant.FRIEND_ONLINE : MessageConstant.FRIEND_OFFLINE);

            // 格式化最后消息时间
            if (item.getLastMessageTime() != null) {
                item.setLastMessageTimeStr(formatTime(item.getLastMessageTime()));
            }
        });

        return chatList;
    }

    @Override
    public UnreadMessageVO getUnreadCount(Long userId) {
        log.info(MessageConstant.GET_UNREAD_LOG, userId);

        // 查询未读消息数量（按好友分组）
        List<Map<String, Object>> unreadList = chatMapper.selectUnreadCount(userId);

        Map<Long, Integer> unreadCounts = new HashMap<>();
        int totalUnread = 0;

        for (Map<String, Object> item : unreadList) {
            Long fromUserId = (Long) item.get("from_user_id");
            Integer count = ((Long) item.get("count")).intValue();
            unreadCounts.put(fromUserId, count);
            totalUnread += count;
        }

        UnreadMessageVO result = new UnreadMessageVO();
        result.setUnreadCounts(unreadCounts);
        result.setTotalUnread(totalUnread);

        return result;
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long friendId) {
        log.info(MessageConstant.MARK_READ_LOG, userId, friendId);

        int updated = chatMapper.updateMessagesToRead(userId, friendId);
        log.info("已将 {} 条消息标记为已读", updated);
    }

    /**
     * 标记指定消息为已读
     */
    @Transactional
    public void markMessagesAsRead(Long userId, List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }
        log.info("标记消息为已读 - 用户ID：{}，消息ID列表：{}", userId, messageIds);

        int updated = chatMapper.updateMessagesToReadByIds(userId, messageIds);
        log.info("已将 {} 条消息标记为已读", updated);
    }

    @Override
    @Transactional
    public void deleteChatHistory(Long userId, Long friendId) {
        log.info(MessageConstant.DELETE_HISTORY_LOG, userId, friendId);

        int deleted = chatMapper.deleteChatHistory(userId, friendId);
        log.info("已删除 {} 条聊天记录", deleted);
    }

    @Override
    public ChatListVO getChatSessionInfo(Long userId, Long friendId) {
        // 获取好友信息
        User friend = userMapper.getById(friendId);
        if (friend == null) {
            throw new RuntimeException(MessageConstant.USER_NOT_EXIST);
        }

        // 获取未读消息数量
        Integer unreadCount = chatMapper.selectUnreadCountWithFriend(userId, friendId);

        // 获取最后一条消息
        ChatMessage lastMessage = chatMapper.selectLastMessage(userId, friendId);

        ChatListVO chatListVO = new ChatListVO();
        chatListVO.setFriendId(friendId);
        chatListVO.setFriendName(friend.getUsername());
        chatListVO.setFriendAvatar(friend.getAvatar());

        // 检查是否在线
        boolean isOnline = checkUserOnline(friendId);
        chatListVO.setIsOnline(isOnline);
        chatListVO.setOnlineStatus(isOnline ? MessageConstant.FRIEND_ONLINE : MessageConstant.FRIEND_OFFLINE);

        chatListVO.setUnreadCount(unreadCount != null ? unreadCount : 0);

        if (lastMessage != null) {
            chatListVO.setLastMessage(lastMessage.getContent());
            chatListVO.setLastMessageTime(lastMessage.getCreateTime());
            chatListVO.setLastMessageTimeStr(formatTime(lastMessage.getCreateTime()));
        }

        return chatListVO;
    }

    @Override
    public OnlineStatusVO getOnlineStatus(Long userId, Long friendId) {
        log.info(MessageConstant.GET_ONLINE_STATUS_LOG, userId, friendId);

        boolean isOnline = checkUserOnline(friendId);
        String lastActive = getLastActiveTime(friendId);

        OnlineStatusVO statusVO = new OnlineStatusVO();
        statusVO.setUserId(friendId);
        statusVO.setIsOnline(isOnline);
        statusVO.setOnlineStatus(isOnline ? MessageConstant.FRIEND_ONLINE : MessageConstant.FRIEND_OFFLINE);
        statusVO.setLastActiveTime(lastActive);

        return statusVO;
    }

    @Override
    public void updateUserOnlineStatus(Long userId) {
        String onlineKey = RedisConstant.USER_ONLINE_PREFIX + userId;
        String lastActiveKey = RedisConstant.USER_LAST_ACTIVE_PREFIX + userId;

        // 更新在线状态（5分钟过期）
        redisTemplate.opsForValue().set(onlineKey, "1",
                RedisConstant.USER_ONLINE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // 更新最后活跃时间
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        redisTemplate.opsForValue().set(lastActiveKey, now);
    }

    @Override
    public DeferredResult<LongPollingResponseVO> longPollingMessages(Long userId, Long lastMsgId) {
        log.info(MessageConstant.LONG_POLLING_CONNECT_LOG, userId, lastMsgId);

        // 创建DeferredResult，设置25秒超时（比前端30秒稍短，避免前端先超时）
        DeferredResult<LongPollingResponseVO> result = new DeferredResult<>(25000L);

        // 先检查是否有新消息
        List<ChatMessage> newMessages = chatMapper.selectAllUnreadMessages(userId, lastMsgId);
        if (!newMessages.isEmpty()) {
            // 有新消息，立即返回
            LongPollingResponseVO response = createLongPollingResponse(newMessages, true, "long-polling");
            result.setResult(response);
            log.info(MessageConstant.LONG_POLLING_NEW_MESSAGE_LOG, userId, newMessages.size());
            return result;
        }

        // 没有新消息，加入等待队列
        waitingRequests.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(result);

        // 超时处理
        result.onTimeout(() -> {
            waitingRequests.computeIfPresent(userId, (k, list) -> {
                list.remove(result);
                return list.isEmpty() ? null : list;
            });

            // 超时返回空数据
            LongPollingResponseVO timeoutResponse = new LongPollingResponseVO();
            timeoutResponse.setHasNew(false);
            timeoutResponse.setMessages(Collections.emptyList());
            timeoutResponse.setLastMsgId(lastMsgId);
            timeoutResponse.setConnectionType("long-polling");
            timeoutResponse.setNextPollInterval(1000); // 建议1秒后重试

            result.setResult(timeoutResponse);
            log.info(MessageConstant.LONG_POLLING_TIMEOUT_LOG, userId);
        });

        // 错误处理
        result.onError((throwable) -> {
            waitingRequests.computeIfPresent(userId, (k, list) -> {
                list.remove(result);
                return list.isEmpty() ? null : list;
            });
            log.error("长轮询发生错误，用户ID：{}", userId, throwable);
        });

        return result;
    }

    @Override
    public LongPollingResponseVO pollingMessages(Long userId, Long lastMsgId) {
        // 简单轮询降级方案
        log.info("简单轮询，用户ID：{}，最后消息ID：{}", userId, lastMsgId);

        List<ChatMessage> newMessages = chatMapper.selectAllUnreadMessages(userId, lastMsgId);

        if (!newMessages.isEmpty()) {
            return createLongPollingResponse(newMessages, true, "polling");
        } else {
            LongPollingResponseVO response = new LongPollingResponseVO();
            response.setHasNew(false);
            response.setMessages(Collections.emptyList());
            response.setLastMsgId(lastMsgId);
            response.setConnectionType("polling");
            // 动态调整轮询间隔：如果没有消息，逐渐增大间隔
            response.setNextPollInterval(getAdaptivePollInterval(userId, false));
            return response;
        }
    }

    @Override
    @Async
    public void notifyNewMessage(Long toUserId, ChatMessageVO message) {
        // 获取该用户的所有等待请求
        List<DeferredResult<LongPollingResponseVO>> requests = waitingRequests.get(toUserId);

        if (requests != null && !requests.isEmpty()) {
            // 创建响应
            LongPollingResponseVO response = new LongPollingResponseVO();
            response.setHasNew(true);
            response.setMessages(Collections.singletonList(message));
            response.setLastMsgId(message.getId());
            response.setConnectionType("long-polling");
            response.setNextPollInterval(0); // 立即再次连接

            // 通知所有等待请求
            for (DeferredResult<LongPollingResponseVO> result : requests) {
                try {
                    result.setResult(response);
                } catch (Exception e) {
                    log.error("通知等待请求失败", e);
                }
            }

            // 清空等待队列
            waitingRequests.remove(toUserId);

            log.info("已通知用户 {} 的 {} 个等待请求", toUserId, requests.size());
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

    /**
     * 获取用户最后活跃时间
     */
    private String getLastActiveTime(Long userId) {
        String lastActiveKey = RedisConstant.USER_LAST_ACTIVE_PREFIX + userId;
        String value = redisTemplate.opsForValue().get(lastActiveKey);
        return value != null ? value : "未知";
    }

    /**
     * 转换实体为VO
     */
    private ChatMessageVO convertToVO(ChatMessage chatMessage) {
        ChatMessageVO vo = new ChatMessageVO();
        BeanUtils.copyProperties(chatMessage, vo);

        // 获取发送方信息
        User fromUser = userMapper.getById(chatMessage.getFromUserId());
        if (fromUser != null) {
            vo.setFromUserName(fromUser.getUsername());
            vo.setFromUserAvatar(fromUser.getAvatar());
        }

        // 获取接收方信息
        User toUser = userMapper.getById(chatMessage.getToUserId());
        if (toUser != null) {
            vo.setToUserName(toUser.getUsername());
        }

        // 格式化时间
        if (chatMessage.getCreateTime() != null) {
            vo.setCreateTimeStr(formatTime(chatMessage.getCreateTime()));
        }

        return vo;
    }

    /**
     * 格式化时间
     */
    private String formatTime(LocalDateTime time) {
        LocalDateTime now = LocalDateTime.now();

        if (time.toLocalDate().equals(now.toLocalDate())) {
            // 今天：显示时分
            return String.format("%02d:%02d", time.getHour(), time.getMinute());
        } else if (time.toLocalDate().equals(now.minusDays(1).toLocalDate())) {
            // 昨天
            return "昨天 " + String.format("%02d:%02d", time.getHour(), time.getMinute());
        } else if (time.getYear() == now.getYear()) {
            // 今年：显示月-日
            return String.format("%02d-%02d", time.getMonthValue(), time.getDayOfMonth());
        } else {
            // 往年：显示年-月-日
            return String.format("%d-%02d-%02d", time.getYear(), time.getMonthValue(), time.getDayOfMonth());
        }
    }

    /**
     * 创建长轮询响应
     */
    private LongPollingResponseVO createLongPollingResponse(List<ChatMessage> messages, boolean hasNew, String type) {
        LongPollingResponseVO response = new LongPollingResponseVO();
        response.setHasNew(hasNew);

        if (hasNew && !messages.isEmpty()) {
            List<ChatMessageVO> messageVOS = messages.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            response.setMessages(messageVOS);
            response.setLastMsgId(messages.get(messages.size() - 1).getId());
        } else {
            response.setMessages(Collections.emptyList());
            response.setLastMsgId(0L);
        }

        response.setConnectionType(type);
        response.setNextPollInterval(getAdaptivePollInterval(messages.isEmpty() ? 0L : messages.get(0).getToUserId(), hasNew));

        return response;
    }

    /**
     * 获取自适应轮询间隔
     */
    private Integer getAdaptivePollInterval(Long userId, boolean hasNew) {
        if (hasNew) {
            // 有新消息，快速轮询
            lastMsgIdCache.put(userId, 0L);
            return 500; // 500毫秒
        } else {
            // 无新消息，逐渐增加间隔
            Long lastInterval = lastMsgIdCache.getOrDefault(userId, 1000L);
            long newInterval = Math.min(lastInterval * 2, 10000); // 最大10秒
            lastMsgIdCache.put(userId, newInterval);
            return (int) newInterval;
        }
    }

    /**
     * 检查超时请求
     */
    private void checkTimeouts() {
        // 这个方法现在由DeferredResult的onTimeout处理，不需要额外实现
    }

    @Override
    public boolean withdrawMessage(Long userId, Long messageId) {
        log.info("撤回消息 - 用户ID：{}，消息ID：{}", userId, messageId);
        
        // 查询消息
        ChatMessage message = chatMapper.getMessageById(messageId);
        if (message == null) {
            log.warn("消息不存在 - 消息ID：{}", messageId);
            return false;
        }
        
        // 检查是否是发送方
        if (!message.getFromUserId().equals(userId)) {
            log.warn("无权撤回 - 用户ID：{}不是消息发送方", userId);
            return false;
        }
        
        // 检查是否在2分钟内
        LocalDateTime createTime = message.getCreateTime();
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(createTime, now).toMinutes();
        if (minutes > 2) {
            log.warn("超过2分钟，无法撤回 - 消息ID：{}，已过去{}分钟", messageId, minutes);
            return false;
        }
        
        // 执行撤回
        int result = chatMapper.withdrawMessage(messageId, userId);
        if (result > 0) {
            log.info("消息撤回成功 - 消息ID：{}", messageId);
            
            // 通知对方消息已撤回
            ChatMessageVO vo = new ChatMessageVO();
            vo.setId(messageId);
            vo.setFromUserId(message.getFromUserId());
            vo.setToUserId(message.getToUserId());
            vo.setContent("消息已撤回");
            vo.setMessageType(message.getMessageType());
            vo.setIsWithdrawn(1);
            vo.setCreateTime(message.getCreateTime());
            notifyNewMessage(message.getToUserId(), vo);
            
            return true;
        }
        
        return false;
    }

    @Override
    public boolean deleteMessage(Long userId, Long messageId) {
        log.info("删除消息 - 用户ID：{}，消息ID：{}", userId, messageId);
        
        // 查询消息
        ChatMessage message = chatMapper.getMessageById(messageId);
        if (message == null) {
            log.warn("消息不存在 - 消息ID：{}", messageId);
            return false;
        }
        
        // 检查是否是参与者
        if (!message.getFromUserId().equals(userId) && !message.getToUserId().equals(userId)) {
            log.warn("无权删除 - 用户ID：{}不是消息参与者", userId);
            return false;
        }
        
        // 执行删除（标记删除）
        int result = chatMapper.deleteMessageForUser(messageId, userId, message.getFromUserId());
        if (result > 0) {
            log.info("消息删除成功 - 消息ID：{}，用户ID：{}", messageId, userId);
            return true;
        }
        
        return false;
    }
}