package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.SendMessageDTO;
import com.edu.b_f_m_share.vo.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.List;
import java.util.Map;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /**
     * 发送消息
     * @param userId 发送方用户ID
     * @param sendMessageDTO 发送消息DTO
     * @return 发送的消息VO
     */
    ChatMessageVO sendMessage(Long userId, SendMessageDTO sendMessageDTO);

    /**
     * 获取聊天历史记录
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @param pageQueryDTO 分页查询参数
     * @return 聊天消息列表
     */
    List<ChatMessageVO> getChatHistory(Long userId, Long friendId, PageQueryDTO pageQueryDTO);

    /**
     * 获取聊天历史记录总数
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @return 总记录数
     */
    Long countChatHistory(Long userId, Long friendId);

    /**
     * 获取聊天列表（最近联系人）
     * @param userId 当前用户ID
     * @return 聊天列表
     */
    List<ChatListVO> getChatList(Long userId);

    /**
     * 获取未读消息数量
     * @param userId 当前用户ID
     * @return 未读消息VO
     */
    UnreadMessageVO getUnreadCount(Long userId);

    /**
     * 标记消息为已读（与好友的所有消息）
     * @param userId 当前用户ID
     * @param friendId 好友ID
     */
    void markAsRead(Long userId, Long friendId);

    /**
     * 标记指定消息为已读
     * @param userId 当前用户ID
     * @param messageIds 消息ID列表
     */
    void markMessagesAsRead(Long userId, List<Long> messageIds);

    /**
     * 删除聊天记录
     * @param userId 当前用户ID
     * @param friendId 好友ID
     */
    void deleteChatHistory(Long userId, Long friendId);

    /**
     * 获取聊天会话信息
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @return 聊天列表VO
     */
    ChatListVO getChatSessionInfo(Long userId, Long friendId);

    /**
     * 获取好友在线状态
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @return 在线状态VO
     */
    OnlineStatusVO getOnlineStatus(Long userId, Long friendId);

    /**
     * 更新用户在线状态
     * @param userId 用户ID
     */
    void updateUserOnlineStatus(Long userId);

    /**
     * 长轮询获取新消息
     * @param userId 用户ID
     * @param lastMsgId 最后一条消息ID
     * @return DeferredResult异步结果
     */
    DeferredResult<LongPollingResponseVO> longPollingMessages(Long userId, Long lastMsgId);

    /**
     * 简单轮询获取新消息（降级方案）
     * @param userId 用户ID
     * @param lastMsgId 最后一条消息ID
     * @return 长轮询响应VO
     */
    LongPollingResponseVO pollingMessages(Long userId, Long lastMsgId);

    /**
     * 有新消息时通知等待的长轮询
     * @param toUserId 接收方用户ID
     * @param message 新消息
     */
    void notifyNewMessage(Long toUserId, ChatMessageVO message);

    /**
     * 撤回消息（2分钟内）
     * @param userId 当前用户ID
     * @param messageId 消息ID
     * @return 是否成功撤回
     */
    boolean withdrawMessage(Long userId, Long messageId);

    /**
     * 删除消息（仅对自己不可见）
     * @param userId 当前用户ID
     * @param messageId 消息ID
     * @return 是否成功删除
     */
    boolean deleteMessage(Long userId, Long messageId);
}