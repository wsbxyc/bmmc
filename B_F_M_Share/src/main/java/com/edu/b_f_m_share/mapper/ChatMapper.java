package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.ChatMessage;
import com.edu.b_f_m_share.vo.ChatListVO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 聊天数据访问层接口
 */
@Mapper
public interface ChatMapper {

    /**
     * 插入聊天消息
     * @param chatMessage 聊天消息实体
     */
    void insert(ChatMessage chatMessage);

    /**
     * 批量插入聊天消息
     * @param messages 聊天消息列表
     */
    void insertBatch(@Param("list") List<ChatMessage> messages);

    /**
     * 根据ID查询聊天消息
     * @param id 消息ID
     * @return 聊天消息实体
     */
    ChatMessage getById(@Param("id") Long id);

    /**
     * 查询聊天历史记录（分页）
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @param offset 偏移量
     * @param limit 每页条数
     * @return 聊天消息列表
     */
    List<ChatMessage> selectChatHistory(@Param("userId") Long userId,
                                        @Param("friendId") Long friendId,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    /**
     * 查询聊天历史记录总数
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @return 总数
     */
    Long countChatHistory(@Param("userId") Long userId,
                          @Param("friendId") Long friendId);

    /**
     * 查询指定ID之后的新消息
     * @param userId 当前用户ID
     * @param friendId 好友ID
     * @param lastMsgId 最后一条消息ID
     * @return 新消息列表
     */
    List<ChatMessage> selectNewMessages(@Param("userId") Long userId,
                                        @Param("friendId") Long friendId,
                                        @Param("lastMsgId") Long lastMsgId);

    /**
     * 查询所有未读消息（用于长轮询）
     * @param userId 用户ID
     * @param lastMsgId 最后一条消息ID
     * @return 未读消息列表
     */
    List<ChatMessage> selectAllUnreadMessages(@Param("userId") Long userId,
                                              @Param("lastMsgId") Long lastMsgId);

    /**
     * 查询最近联系人列表
     * @param userId 用户ID
     * @return 聊天列表VO
     */
    List<ChatListVO> selectRecentChats(@Param("userId") Long userId);

    /**
     * 查询未读消息数量（按好友分组）
     * @param userId 用户ID
     * @return 未读数量列表
     */
    @MapKey("userid")
    List<Map<String, Object>> selectUnreadCount(@Param("userId") Long userId);

    /**
     * 查询与特定好友的未读消息数量
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 未读数量
     */
    Integer selectUnreadCountWithFriend(@Param("userId") Long userId,
                                        @Param("friendId") Long friendId);

    /**
     * 将消息标记为已读
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 更新的记录数
     */
    int updateMessagesToRead(@Param("userId") Long userId,
                             @Param("friendId") Long friendId);

    /**
     * 将指定消息标记为已读
     * @param userId 用户ID
     * @param messageIds 消息ID列表
     * @return 更新的记录数
     */
    int updateMessagesToReadByIds(@Param("userId") Long userId,
                                  @Param("messageIds") List<Long> messageIds);

    /**
     * 查询最后一条消息
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 聊天消息
     */
    ChatMessage selectLastMessage(@Param("userId") Long userId,
                                  @Param("friendId") Long friendId);

    /**
     * 删除聊天记录
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 删除的记录数
     */
    int deleteChatHistory(@Param("userId") Long userId,
                          @Param("friendId") Long friendId);

    /**
     * 获取用户的所有好友ID
     * @param userId 用户ID
     * @return 好友ID列表
     */
    List<Long> selectFriendIds(@Param("userId") Long userId);

    /**
     * 检查是否是好友关系
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 是否存在
     */
    int checkFriendship(@Param("userId") Long userId,
                        @Param("friendId") Long friendId);

    /**
     * 撤回消息
     * @param messageId 消息ID
     * @param userId 用户ID
     * @return 更新的记录数
     */
    int withdrawMessage(@Param("messageId") Long messageId,
                        @Param("userId") Long userId);

    /**
     * 删除消息（仅标记发送方删除）
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param fromUserId 消息发送方ID
     * @return 更新的记录数
     */
    int deleteMessageForUser(@Param("messageId") Long messageId,
                             @Param("userId") Long userId,
                             @Param("fromUserId") Long fromUserId);

    /**
     * 根据ID查询消息
     * @param messageId 消息ID
     * @return 聊天消息
     */
    ChatMessage getMessageById(@Param("messageId") Long messageId);
}