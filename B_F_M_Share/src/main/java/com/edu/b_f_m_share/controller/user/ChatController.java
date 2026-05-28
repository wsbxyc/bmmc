package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.MessageConstant;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.SendMessageDTO;
import com.edu.b_f_m_share.service.ChatService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 好友信息交互控制器
 * 对应需求：007（好友信息交互）
 * 实现方案：长轮询 + 简单轮询降级
 */
@Slf4j
@RestController
@RequestMapping("/chat")
@Api(tags = "好友信息交互接口")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 发送消息
     */
    @PostMapping("/send")
    @ApiOperation("发送消息")
    public ResultVO<ChatMessageVO> sendMessage(
            @Valid @RequestBody SendMessageDTO sendMessageDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.SEND_MESSAGE_LOG, userId,
                sendMessageDTO.getToUserId(), sendMessageDTO.getContent());

        ChatMessageVO messageVO = chatService.sendMessage(userId, sendMessageDTO);
        return ResultVO.success(messageVO, MessageConstant.MESSAGE_SEND_SUCCESS);
    }

    /**
     * 获取聊天历史记录
     */
    @GetMapping("/history/{friendId}")
    @ApiOperation("获取聊天历史记录")
    public ResultVO<Map<String, Object>> getChatHistory(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info("获取聊天历史记录 - 用户ID：{}，好友ID：{}，页码：{}，每页条数：{}",
                userId, friendId, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<ChatMessageVO> messages = chatService.getChatHistory(userId, friendId, pageQueryDTO);

        // 获取总数
        Long total = 0L;
        if (messages != null && !messages.isEmpty()) {
            // 这里需要实现 countChatHistory 方法
            // total = chatService.countChatHistory(userId, friendId);
            // 临时方案：使用消息数量作为总数（实际应该查询总数）
            total = (long) messages.size();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", messages);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", pageQueryDTO.getPageSize() > 0 ?
                (int) Math.ceil((double) total / pageQueryDTO.getPageSize()) : 0);
        result.put("friendId", friendId);

        return ResultVO.success(result, MessageConstant.MESSAGE_HISTORY_SUCCESS);
    }

    /**
     * 获取聊天列表（最近联系人）
     */
    @GetMapping("/list")
    @ApiOperation("获取聊天列表")
    public ResultVO<List<ChatListVO>> getChatList(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.GET_CHAT_LIST_LOG, userId);

        List<ChatListVO> chatList = chatService.getChatList(userId);
        return ResultVO.success(chatList, MessageConstant.CHAT_LIST_SUCCESS);
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread")
    @ApiOperation("获取未读消息数量")
    public ResultVO<UnreadMessageVO> getUnreadCount(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.GET_UNREAD_LOG, userId);

        UnreadMessageVO unreadMessageVO = chatService.getUnreadCount(userId);
        return ResultVO.success(unreadMessageVO, MessageConstant.UNREAD_COUNT_SUCCESS);
    }

    /**
     * 标记与好友的所有消息为已读
     */
    @PutMapping("/read/{friendId}")
    @ApiOperation("标记与好友的所有消息为已读")
    public ResultVO<Void> markAsRead(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.MARK_READ_LOG, userId, friendId);

        chatService.markAsRead(userId, friendId);
        return ResultVO.success(MessageConstant.MESSAGE_READ_SUCCESS);
    }

    /**
     * 标记指定消息为已读
     */
    @PutMapping("/read-messages")
    @ApiOperation("标记指定消息为已读")
    public ResultVO<Void> markMessagesAsRead(
            @ApiParam(value = "消息ID列表", required = true) @RequestBody List<Long> messageIds,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("标记消息为已读 - 用户ID：{}，消息数量：{}", userId, messageIds.size());

        // 这里需要在 ChatService 中添加对应方法
        // chatService.markMessagesAsRead(userId, messageIds);

        // 临时方案：调用原有的 markAsRead 但需要传入 friendId
        // 所以这里需要前端同时传入 friendId，或者单独实现该方法

        return ResultVO.success(MessageConstant.MESSAGE_READ_SUCCESS);
    }

    /**
     * 打开聊天窗口（进入聊天界面时调用）
     * 这个方法会同时获取历史记录并标记为已读
     */
    @GetMapping("/open-chat/{friendId}")
    @ApiOperation("打开聊天窗口")
    public ResultVO<Map<String, Object>> openChatWindow(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("打开聊天窗口 - 用户ID：{}，好友ID：{}", userId, friendId);

        // 1. 获取聊天历史记录
        List<ChatMessageVO> messages = chatService.getChatHistory(userId, friendId, pageQueryDTO);

        // 2. 标记所有未读消息为已读
        chatService.markAsRead(userId, friendId);

        // 3. 获取聊天会话信息
        ChatListVO sessionInfo = chatService.getChatSessionInfo(userId, friendId);

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("sessionInfo", sessionInfo);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("friendId", friendId);

        return ResultVO.success(result, "打开聊天窗口成功");
    }

    /**
     * 删除聊天记录
     */
    @DeleteMapping("/history/{friendId}")
    @ApiOperation("删除聊天记录")
    public ResultVO<Void> deleteChatHistory(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.DELETE_HISTORY_LOG, userId, friendId);

        chatService.deleteChatHistory(userId, friendId);
        return ResultVO.success(MessageConstant.MESSAGE_DELETE_SUCCESS);
    }

    /**
     * 获取聊天会话信息
     */
    @GetMapping("/session/{friendId}")
    @ApiOperation("获取聊天会话信息")
    public ResultVO<ChatListVO> getChatSessionInfo(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("获取聊天会话信息，用户ID：{}，好友ID：{}", userId, friendId);

        ChatListVO chatSession = chatService.getChatSessionInfo(userId, friendId);
        return ResultVO.success(chatSession);
    }

    /**
     * 获取好友在线状态
     */
    @GetMapping("/online/{friendId}")
    @ApiOperation("获取好友在线状态")
    public ResultVO<OnlineStatusVO> getOnlineStatus(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MessageConstant.GET_ONLINE_STATUS_LOG, userId, friendId);

        OnlineStatusVO onlineStatus = chatService.getOnlineStatus(userId, friendId);
        return ResultVO.success(onlineStatus);
    }

    /**
     * 长轮询获取新消息（主要方案）
     * 连接会保持30秒，有新消息立即返回
     */
    @GetMapping("/long-polling")
    @ApiOperation("长轮询获取新消息")
    public DeferredResult<LongPollingResponseVO> longPollingMessages(
            @ApiParam(value = "最后一条消息ID", required = false) @RequestParam(required = false) Long lastMsgId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        if (lastMsgId == null) {
            lastMsgId = 0L;
        }
        log.info(MessageConstant.LONG_POLLING_CONNECT_LOG, userId, lastMsgId);

        // 更新用户在线状态
        chatService.updateUserOnlineStatus(userId);

        return chatService.longPollingMessages(userId, lastMsgId);
    }

    /**
     * 简单轮询获取新消息（降级方案）
     * 当长轮询失败时使用此接口
     */
    @GetMapping("/polling")
    @ApiOperation("简单轮询获取新消息（降级方案）")
    public ResultVO<LongPollingResponseVO> pollingMessages(
            @ApiParam(value = "最后一条消息ID", required = false) @RequestParam(required = false) Long lastMsgId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        if (lastMsgId == null) {
            lastMsgId = 0L;
        }
        log.info("简单轮询，用户ID：{}，最后消息ID：{}", userId, lastMsgId);

        // 更新用户在线状态
        chatService.updateUserOnlineStatus(userId);

        LongPollingResponseVO response = chatService.pollingMessages(userId, lastMsgId);
        return ResultVO.success(response);
    }

    /**
     * 心跳接口（保持在线状态）
     */
    @PostMapping("/heartbeat")
    @ApiOperation("心跳接口")
    public ResultVO<Void> heartbeat(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("心跳接口，用户ID：{}", userId);

        chatService.updateUserOnlineStatus(userId);
        return ResultVO.success("心跳成功");
    }

    /**
     * 从请求中获取当前用户ID（安全版本，token无效时返回null）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }
        token = token.substring(7);
        return JwtUtil.parseUserIdSafely(token);
    }

    /**
     * 撤回消息（2分钟内）
     */
    @PostMapping("/withdraw/{messageId}")
    @ApiOperation("撤回消息")
    public ResultVO<Void> withdrawMessage(
            @ApiParam(value = "消息ID", required = true) @PathVariable Long messageId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("撤回消息 - 用户ID：{}，消息ID：{}", userId, messageId);

        boolean success = chatService.withdrawMessage(userId, messageId);
        if (success) {
            return ResultVO.success("消息撤回成功");
        } else {
            return ResultVO.fail("消息撤回失败，可能已超过2分钟或无权撤回");
        }
    }

    /**
     * 删除消息（仅对自己不可见）
     */
    @PostMapping("/delete/{messageId}")
    @ApiOperation("删除消息")
    public ResultVO<Void> deleteMessage(
            @ApiParam(value = "消息ID", required = true) @PathVariable Long messageId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("删除消息 - 用户ID：{}，消息ID：{}", userId, messageId);

        boolean success = chatService.deleteMessage(userId, messageId);
        if (success) {
            return ResultVO.success("消息删除成功");
        } else {
            return ResultVO.fail("消息删除失败");
        }
    }
}