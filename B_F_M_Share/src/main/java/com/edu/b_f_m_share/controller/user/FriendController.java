package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.FriendConstant;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.SendFriendRequestDTO;
import com.edu.b_f_m_share.dto.HandleFriendRequestDTO;
import com.edu.b_f_m_share.dto.SetFriendRemarkDTO;
import com.edu.b_f_m_share.service.FriendService;
import com.edu.b_f_m_share.service.SearchService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.FriendRequestVO;
import com.edu.b_f_m_share.vo.FriendVO;
import com.edu.b_f_m_share.vo.ResultVO;
import com.edu.b_f_m_share.vo.UserSimpleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 好友管理控制器
 * 对应需求：好友信息交互中的好友管理功能
 */
@Slf4j
@RestController
@RequestMapping("/friend")
@Api(tags = "好友管理接口")
public class FriendController {

    @Autowired
    private FriendService friendService;

    @Autowired
    private SearchService searchService;

    /**
     * 搜索用户（用于添加好友）
     * 调用SearchService的专门搜索用户方法
     */
    @GetMapping("/search")
    @ApiOperation("搜索用户（用于添加好友）")
    public ResultVO<Map<String, Object>> searchUsers(
            @ApiParam(value = "搜索关键词", required = true) @RequestParam String keyword,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info(FriendConstant.SEARCH_USER_LOG, userId, keyword,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        // 参数校验
        if (keyword == null || keyword.trim().length() < 1) {
            return ResultVO.fail("搜索关键词不能为空");
        }

        // 调用SearchService的专门搜索用户方法
        List<UserSimpleVO> userList = searchService.searchUsers(keyword, userId, pageQueryDTO);
        Long total = searchService.countSearchUsers(keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("list", userList);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));
        result.put("keyword", keyword);

        return ResultVO.success(result, FriendConstant.SEARCH_SUCCESS);
    }

    /**
     * 发送好友请求
     */
    @PostMapping("/request")
    @ApiOperation("发送好友请求")
    public ResultVO<Void> sendFriendRequest(
            @Valid @RequestBody SendFriendRequestDTO sendFriendRequestDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.SEND_REQUEST_LOG, userId,
                sendFriendRequestDTO.getToUserId(), sendFriendRequestDTO.getMessage());

        friendService.sendFriendRequest(userId,
                sendFriendRequestDTO.getToUserId(),
                sendFriendRequestDTO.getMessage());

        return ResultVO.success(FriendConstant.REQUEST_SEND_SUCCESS);
    }

    /**
     * 处理好友请求（同意/拒绝）
     */
    @PutMapping("/request")
    @ApiOperation("处理好友请求")
    public ResultVO<Void> handleFriendRequest(
            @Valid @RequestBody HandleFriendRequestDTO handleFriendRequestDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.HANDLE_REQUEST_LOG, userId,
                handleFriendRequestDTO.getRequestId(), handleFriendRequestDTO.getStatus());

        friendService.handleFriendRequest(userId,
                handleFriendRequestDTO.getRequestId(),
                handleFriendRequestDTO.getStatus());

        String message = handleFriendRequestDTO.getStatus() == 1 ?
                FriendConstant.REQUEST_ACCEPT_SUCCESS : FriendConstant.REQUEST_REJECT_SUCCESS;
        return ResultVO.success(message);
    }

    /**
     * 获取收到的好友请求列表
     */
    @GetMapping("/request/received")
    @ApiOperation("获取收到的好友请求")
    public ResultVO<Map<String, Object>> getReceivedRequests(
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info(FriendConstant.GET_RECEIVED_LOG, userId);

        List<FriendRequestVO> requestList = friendService.getReceivedRequests(userId, pageQueryDTO);
        Long total = friendService.countReceivedRequests(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", requestList);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result, FriendConstant.REQUEST_LIST_SUCCESS);
    }

    /**
     * 获取发送的好友请求列表
     */
    @GetMapping("/request/sent")
    @ApiOperation("获取发送的好友请求")
    public ResultVO<Map<String, Object>> getSentRequests(
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info(FriendConstant.GET_SENT_LOG, userId);

        List<FriendRequestVO> requestList = friendService.getSentRequests(userId, pageQueryDTO);
        Long total = friendService.countSentRequests(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", requestList);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result, FriendConstant.REQUEST_LIST_SUCCESS);
    }

    /**
     * 获取好友列表
     */
    @GetMapping("/list")
    @ApiOperation("获取好友列表")
    public ResultVO<Map<String, Object>> getFriendList(
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info(FriendConstant.GET_FRIEND_LIST_LOG, userId);

        List<FriendVO> friendList = friendService.getFriendList(userId, pageQueryDTO);
        Long total = friendService.countFriendList(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", friendList);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result, FriendConstant.FRIEND_LIST_SUCCESS);
    }

    /**
     * 获取黑名单列表
     */
    @GetMapping("/block/list")
    @ApiOperation("获取黑名单列表")
    public ResultVO<Map<String, Object>> getBlockList(
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info("获取黑名单列表，用户ID：{}", userId);

        List<FriendVO> blockList = friendService.getBlockList(userId, pageQueryDTO);
        Long total = friendService.countBlockList(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", blockList);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result, "获取黑名单列表成功");
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    @ApiOperation("删除好友")
    public ResultVO<Void> deleteFriend(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.DELETE_FRIEND_LOG, userId, friendId);

        friendService.deleteFriend(userId, friendId);
        return ResultVO.success(FriendConstant.FRIEND_DELETE_SUCCESS);
    }

    /**
     * 拉黑/取消拉黑好友
     */
    @PutMapping("/{friendId}/block")
    @ApiOperation("拉黑/取消拉黑好友")
    public ResultVO<Void> blockFriend(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            @ApiParam(value = "是否拉黑：true-拉黑，false-取消拉黑", required = true) @RequestParam Boolean block,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.BLOCK_FRIEND_LOG, userId, friendId, block);

        friendService.blockFriend(userId, friendId, block);

        String message = block ? FriendConstant.BLOCK_SUCCESS : FriendConstant.UNBLOCK_SUCCESS;
        return ResultVO.success(message);
    }

    /**
     * 设置好友备注
     */
    @PutMapping("/remark")
    @ApiOperation("设置好友备注")
    public ResultVO<Void> setFriendRemark(
            @Valid @RequestBody SetFriendRemarkDTO setFriendRemarkDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.SET_REMARK_LOG, userId,
                setFriendRemarkDTO.getFriendId(), setFriendRemarkDTO.getRemark());

        friendService.setFriendRemark(userId,
                setFriendRemarkDTO.getFriendId(),
                setFriendRemarkDTO.getRemark());

        return ResultVO.success(FriendConstant.REMARK_SET_SUCCESS);
    }

    /**
     * 获取好友详情
     */
    @GetMapping("/{friendId}/detail")
    @ApiOperation("获取好友详情")
    public ResultVO<FriendVO> getFriendDetail(
            @ApiParam(value = "好友ID", required = true) @PathVariable Long friendId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.GET_FRIEND_DETAIL_LOG, userId, friendId);

        FriendVO friendDetail = friendService.getFriendDetail(userId, friendId);
        return ResultVO.success(friendDetail);
    }

    /**
     * 检查是否是好友
     */
    @GetMapping("/check/{targetUserId}")
    @ApiOperation("检查是否是好友")
    public ResultVO<Boolean> checkIsFriend(
            @ApiParam(value = "目标用户ID", required = true) @PathVariable Long targetUserId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FriendConstant.CHECK_FRIEND_LOG, userId, targetUserId);

        boolean isFriend = friendService.checkIsFriend(userId, targetUserId);
        return ResultVO.success(isFriend);
    }

    /**
     * 获取好友申请未读数
     */
    @GetMapping("/request/unread/count")
    @ApiOperation("获取好友申请未读数")
    public ResultVO<Long> getUnreadFriendRequestCount(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取好友申请未读数，用户ID：{}", userId);

        Long unreadCount = friendService.getUnreadFriendRequestCount(userId);
        return ResultVO.success(unreadCount);
    }

    /**
     * 标记好友申请为已读
     */
    @PutMapping("/request/read")
    @ApiOperation("标记好友申请为已读")
    public ResultVO<Void> markFriendRequestsAsRead(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("标记好友申请为已读，用户ID：{}", userId);

        friendService.markFriendRequestsAsRead(userId);
        return ResultVO.success("已标记为已读");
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
}