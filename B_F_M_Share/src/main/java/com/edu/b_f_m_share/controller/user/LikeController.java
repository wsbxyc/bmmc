package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.edu.b_f_m_share.service.LikeService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/like")
@Api(tags = "点赞接口")
public class LikeController {

    @Autowired
    private LikeService likeService;

    /**
     * 点赞
     */
    @PostMapping("/{targetType}/{targetId}")
    @ApiOperation("点赞")
    public ResultVO<Map<String, Object>> like(
            @ApiParam(value = "目标类型：0-动态，1-评论", required = true)
            @PathVariable Integer targetType,
            @ApiParam(value = "目标ID", required = true)
            @PathVariable Long targetId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("用户{}点赞{}-{}", userId, targetType, targetId);

        likeService.like(userId, targetId, targetType);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", true);
        result.put("likeCount", likeService.getLikeCount(targetId, targetType));
        result.put("targetId", targetId);
        result.put("targetType", targetType);

        return ResultVO.success(result, InteractionConstants.MSG_LIKE_SUCCESS);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/{targetType}/{targetId}")
    @ApiOperation("取消点赞")
    public ResultVO<Map<String, Object>> unlike(
            @ApiParam(value = "目标类型：0-动态，1-评论", required = true)
            @PathVariable Integer targetType,
            @ApiParam(value = "目标ID", required = true)
            @PathVariable Long targetId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("用户{}取消点赞{}-{}", userId, targetType, targetId);

        likeService.unlike(userId, targetId, targetType);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", likeService.getLikeCount(targetId, targetType));
        result.put("targetId", targetId);
        result.put("targetType", targetType);

        return ResultVO.success(result, InteractionConstants.MSG_UNLIKE_SUCCESS);
    }

    /**
     * 检查是否已点赞
     */
    @GetMapping("/check/{targetType}/{targetId}")
    @ApiOperation("检查是否已点赞")
    public ResultVO<Map<String, Object>> checkLiked(
            @ApiParam(value = "目标类型：0-动态，1-评论", required = true)
            @PathVariable Integer targetType,
            @ApiParam(value = "目标ID", required = true)
            @PathVariable Long targetId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);

        boolean liked = likeService.checkUserLiked(userId, targetId, targetType);
        int likeCount = likeService.getLikeCount(targetId, targetType);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        result.put("likeCount", likeCount);
        result.put("targetId", targetId);
        result.put("targetType", targetType);

        return ResultVO.success(result);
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