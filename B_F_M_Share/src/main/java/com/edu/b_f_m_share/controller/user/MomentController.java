package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.edu.b_f_m_share.constant.ViolationTipsConstant;
import com.edu.b_f_m_share.dto.MomentOperateDTO;
import java.text.MessageFormat;
import com.edu.b_f_m_share.dto.MomentPublishDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.LikeService;
import com.edu.b_f_m_share.service.MomentService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.MomentVO;
import com.edu.b_f_m_share.vo.ResultVO;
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
 * 动态模块控制器
 * 负责处理动态的发布、查询、互动等功能
 * 注意：评论相关功能已移交给 CommentController
 */
@Slf4j
@RestController
@RequestMapping("/moment")
@Api(tags = "动态模块接口")
public class MomentController {

    @Autowired
    private MomentService momentService;

    @Autowired
    private LikeService likeService;

    /**
     * 发布动态
     */
    @PostMapping("/publish")
    @ApiOperation("发布动态")
    public ResultVO<MomentVO> publishMoment(@Valid @RequestBody MomentPublishDTO momentPublishDTO,
                                            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        momentPublishDTO.setId(userId);
        log.info("发布动态，用户ID：{}，操作类型：{}，可见性：{}，内容：{}",
                userId, InteractionConstants.OP_PUBLISH,
                momentPublishDTO.getVisibilityDesc(), momentPublishDTO.getContent());

        MomentVO momentVO = momentService.publishMoment(momentPublishDTO);
        
        // 检查审核状态
        if (momentVO.getAuditStatus() != null && momentVO.getAuditStatus() == 0) {
            String msg = MessageFormat.format(ViolationTipsConstant.User.PUBLISH_VIOLATION, "动态", "发布");
            return ResultVO.success(momentVO, msg);
        }
        
        return ResultVO.success(momentVO, InteractionConstants.MSG_PUBLISH_SUCCESS);
    }

    /**
     * 查询动态列表（首页）- 根据可见性过滤
     */
    @GetMapping("/list")
    @ApiOperation("查询动态列表")
    public ResultVO<Map<String, Object>> getMomentList(@Valid PageQueryDTO pageQueryDTO,
                                                       @ApiParam(value = "可见性过滤（0-所有人可见，1-好友可见，2-仅自己可见，不传则查询所有有权限的）")
                                                       @RequestParam(required = false) Integer visibility,
                                                       HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (visibility == null) {
            visibility = InteractionConstants.VISIBILITY_PUBLIC;
        }
        pageQueryDTO.checkSortType();
        log.info("查询动态列表，用户ID：{}，可见性过滤：{}，页码：{}，每页条数：{}，排序字段：{}，排序方式：{}",
                userId, visibility, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize(),
                pageQueryDTO.getSortField(), pageQueryDTO.getSortTypeAsString());

        List<MomentVO> list = momentService.getMomentList(userId, visibility, pageQueryDTO);
        Long total = momentService.getMomentTotal(userId, visibility, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 查询好友动态列表
     */
    @GetMapping("/friend")
    @ApiOperation("查询好友动态列表")
    public ResultVO<Map<String, Object>> getFriendMoments(@Valid PageQueryDTO pageQueryDTO,
                                                          HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info("查询好友动态列表，用户ID：{}，可见性：{}，页码：{}，每页条数：{}",
                userId, InteractionConstants.VISIBILITY_FRIEND,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<MomentVO> list = momentService.getFriendMoments(userId, pageQueryDTO);
        Long total = momentService.getFriendMomentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 查询仅自己可见的动态
     */
    @GetMapping("/private")
    @ApiOperation("查询仅自己可见的动态")
    public ResultVO<Map<String, Object>> getPrivateMoments(@Valid PageQueryDTO pageQueryDTO,
                                                           HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();
        log.info("查询仅自己可见的动态，用户ID：{}，可见性：{}，页码：{}，每页条数：{}",
                userId, InteractionConstants.VISIBILITY_PRIVATE,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<MomentVO> list = momentService.getPrivateMoments(userId, pageQueryDTO);
        Long total = momentService.getPrivateMomentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 查询动态详情（包含权限验证）
     */
    @GetMapping("/detail/{momentId}")
    @ApiOperation("查询动态详情")
    public ResultVO<MomentVO> getMomentDetail(@PathVariable Long momentId,
                                              HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("查询动态详情，用户ID：{}，动态ID：{}", userId, momentId);

        MomentVO momentVO = momentService.getMomentDetail(userId, momentId);

        if (momentVO == null) {
            return ResultVO.fail("动态不存在");
        }

        if (!momentVO.getHasPermission()) {
            return ResultVO.fail("您没有权限查看此动态");
        }

        return ResultVO.success(momentVO);
    }

    /**
     * 删除动态
     */
    @DeleteMapping("/delete/{momentId}")
    @ApiOperation("删除动态")
    public ResultVO<Void> deleteMoment(@PathVariable Long momentId,
                                       HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("删除动态，用户ID：{}，动态ID：{}，操作类型：{}",
                userId, momentId, InteractionConstants.OP_DELETE);

        momentService.deleteMoment(userId, momentId);
        return ResultVO.success(InteractionConstants.MSG_DELETE_SUCCESS);
    }

    /**
     * 修改动态可见性
     */
    @PutMapping("/visibility/{momentId}")
    @ApiOperation("修改动态可见性")
    public ResultVO<Void> updateVisibility(@PathVariable Long momentId,
                                           @RequestParam Integer visibility,
                                           HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("修改动态可见性，用户ID：{}，动态ID：{}，新可见性：{}", userId, momentId, visibility);

        momentService.updateVisibility(userId, momentId, visibility);
        return ResultVO.success("可见性修改成功");
    }

    /**
     * 点赞动态
     */
    @PostMapping("/like/{momentId}")
    @ApiOperation("点赞动态")
    public ResultVO<Map<String, Object>> likeMoment(
            @PathVariable Long momentId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("点赞动态，用户ID：{}，动态ID：{}", userId, momentId);

        // 使用 LikeService 进行点赞
        likeService.like(userId, momentId, 0); // 0-动态类型

        Map<String, Object> result = new HashMap<>();
        result.put("liked", true);
        result.put("likeCount", likeService.getLikeCount(momentId, 0));
        result.put("momentId", momentId);

        return ResultVO.success(result, InteractionConstants.MSG_LIKE_SUCCESS);
    }

    /**
     * 取消点赞动态
     */
    @DeleteMapping("/like/{momentId}")
    @ApiOperation("取消点赞动态")
    public ResultVO<Map<String, Object>> unlikeMoment(
            @PathVariable Long momentId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("取消点赞动态，用户ID：{}，动态ID：{}", userId, momentId);

        // 使用 LikeService 取消点赞
        likeService.unlike(userId, momentId, 0); // 0-动态类型

        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", likeService.getLikeCount(momentId, 0));
        result.put("momentId", momentId);

        return ResultVO.success(result, InteractionConstants.MSG_UNLIKE_SUCCESS);
    }

    /**
     * 收藏动态
     */
    @PostMapping("/collect")
    @ApiOperation("收藏动态")
    public ResultVO<Void> collectMoment(@Valid @RequestBody MomentOperateDTO momentOperateDTO,
                                        HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        momentOperateDTO.setUserId(userId);
        momentOperateDTO.setOperateType(InteractionConstants.OP_COLLECT);

        log.info("收藏动态，用户ID：{}，动态ID：{}，操作类型：{}",
                userId, momentOperateDTO.getDynamicId(), InteractionConstants.OP_COLLECT);

        momentService.collectMoment(momentOperateDTO);
        return ResultVO.success(momentOperateDTO.getSuccessMessage());
    }

    /**
     * 取消收藏
     */
    @PostMapping("/uncollect")
    @ApiOperation("取消收藏")
    public ResultVO<Void> uncollectMoment(@Valid @RequestBody MomentOperateDTO momentOperateDTO,
                                          HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        momentOperateDTO.setUserId(userId);
        momentOperateDTO.setOperateType(InteractionConstants.OP_UNCOLLECT);

        log.info("取消收藏，用户ID：{}，动态ID：{}，操作类型：{}",
                userId, momentOperateDTO.getDynamicId(), InteractionConstants.OP_UNCOLLECT);

        momentService.uncollectMoment(momentOperateDTO);
        return ResultVO.success(momentOperateDTO.getSuccessMessage());
    }

    /**
     * 获取用户发布的动态列表
     */
    @GetMapping("/user/{targetUserId}")
    @ApiOperation("获取用户发布的动态列表")
    public ResultVO<Map<String, Object>> getUserMoments(@PathVariable Long targetUserId,
                                                        @Valid PageQueryDTO pageQueryDTO,
                                                        @ApiParam(value = "可见性过滤（0-所有人可见，1-好友可见，2-仅自己可见，不传则查询所有有权限的）")
                                                        @RequestParam(required = false) Integer visibility,
                                                        HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取用户动态列表，当前用户ID：{}，目标用户ID：{}，可见性过滤：{}，页码：{}，每页条数：{}",
                userId, targetUserId, visibility, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<MomentVO> list = momentService.getUserMoments(userId, targetUserId, visibility, pageQueryDTO);
        Long total = momentService.getUserMomentsTotal(userId, targetUserId, visibility, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取我点赞的动态
     */
    @GetMapping("/my/likes")
    @ApiOperation("获取我点赞的动态")
    public ResultVO<Map<String, Object>> getMyLikedMoments(@Valid PageQueryDTO pageQueryDTO,
                                                           HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取我点赞的动态，用户ID：{}，状态：{}，页码：{}，每页条数：{}",
                userId, InteractionConstants.STATUS_YES,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<MomentVO> list = momentService.getMyLikedMoments(userId, pageQueryDTO);
        Long total = momentService.getMyLikedMomentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取我收藏的动态
     */
    @GetMapping("/my/collects")
    @ApiOperation("获取我收藏的动态")
    public ResultVO<Map<String, Object>> getMyCollectedMoments(@Valid PageQueryDTO pageQueryDTO,
                                                               HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取我收藏的动态，用户ID：{}，状态：{}，页码：{}，每页条数：{}",
                userId, InteractionConstants.STATUS_YES,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<MomentVO> list = momentService.getMyCollectedMoments(userId, pageQueryDTO);
        Long total = momentService.getMyCollectedMomentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取我评论过的动态
     * 注意：此方法现在调用 CommentService 获取数据
     */
    @GetMapping("/my/commented")
    @ApiOperation("获取我评论过的动态")
    public ResultVO<Map<String, Object>> getMyCommentedMoments(@Valid PageQueryDTO pageQueryDTO,
                                                               HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取我评论过的动态，用户ID：{}，评论类型：{}，页码：{}，每页条数：{}",
                userId, InteractionConstants.COMMENT_TYPE_MOMENT,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        // 调用 CommentService 获取用户评论过的动态ID列表
        // 然后再通过 MomentService 获取动态详情
        List<MomentVO> list = momentService.getMyCommentedMoments(userId, pageQueryDTO);
        Long total = momentService.getMyCommentedMomentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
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
