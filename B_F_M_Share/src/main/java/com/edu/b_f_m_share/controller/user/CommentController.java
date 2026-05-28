package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.edu.b_f_m_share.constant.ViolationTipsConstant;
import com.edu.b_f_m_share.dto.CommentDTO;
import java.text.MessageFormat;
import com.edu.b_f_m_share.dto.CommentUpdateDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.service.ReportService;
import com.edu.b_f_m_share.service.LikeService;
import com.edu.b_f_m_share.service.MomentService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.CommentVO;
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
 * 评论模块控制器
 * 支持动态评论和书影音评论，以及评论同步动态功能
 */
@Slf4j
@RestController
@RequestMapping("/comment")
@Api(tags = "评论模块接口")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private MomentService momentService;
    @Autowired
    private LikeService likeService;

    /**
     * 发布评论（支持动态、图书、电影、音乐）
     * 对应需求：005（动态评论）、017（书影音评价）
     */
    @PostMapping("/publish")
    @ApiOperation("发布评论")
    public ResultVO<CommentVO> publishComment(@Valid @RequestBody CommentDTO commentDTO,
                                              HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        commentDTO.setUserId(userId);

        // 根据目标类型记录不同日志
        String targetTypeDesc = getTargetTypeDesc(commentDTO.getTargetType());
        log.info("发布评论，用户ID：{}，目标类型：{}，目标ID：{}，评分：{}，同步动态：{}，内容：{}",
                userId, targetTypeDesc, commentDTO.getTargetId(),
                commentDTO.getRating(), commentDTO.getSyncToMoment(),
                commentDTO.getCommentContent());

        // 发布评论（如果syncToMoment为true，会在service内部自动创建动态）
        CommentVO commentVO = commentService.publishComment(commentDTO);

        // 检查审核状态
        if (commentVO.getAuditStatus() != null && commentVO.getAuditStatus() == 0) {
            String msg = MessageFormat.format(ViolationTipsConstant.User.PUBLISH_VIOLATION, "评论", "发布");
            return ResultVO.success(commentVO, msg);
        }

        String successMsg = commentDTO.isMediaComment() ?
                "评价发布成功" : InteractionConstants.MSG_COMMENT_SUCCESS;

        return ResultVO.success(commentVO, successMsg);
    }

    /**
     * 获取评论列表（按目标类型和目标ID）
     * 对应需求：005（动态评论）、009-011（书影音评论）
     */
    @GetMapping("/list")
    @ApiOperation("获取评论列表")
    public ResultVO<Map<String, Object>> getCommentList(
            @ApiParam(value = "目标类型（0-动态，1-图书，2-电影，3-音乐）", required = true)
            @RequestParam Integer targetType,
            @ApiParam(value = "目标ID", required = true)
            @RequestParam Long targetId,
            @ApiParam(value = "排序方式（0-最新，1-最热）")
            @RequestParam(defaultValue = "0") Integer sortType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.setSortType(sortType);
        pageQueryDTO.checkSortType();

        String targetTypeDesc = getTargetTypeDesc(targetType);
        log.info("获取评论列表，用户ID：{}，目标类型：{}，目标ID：{}，排序：{}，页码：{}，每页条数：{}",
                userId, targetTypeDesc, targetId,
                sortType == 0 ? "最新" : "最热",
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        List<CommentVO> list = commentService.getCommentList(userId, targetType, targetId, pageQueryDTO);
        Long total = commentService.getCommentTotal(targetType, targetId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 举报评论（支持多级评论）
     */
    @PostMapping("/report/{commentId}")
    @ApiOperation("举报评论")
    public ResultVO<Void> reportComment(@PathVariable Long commentId,
                                        @RequestBody Map<String, Object> body,
                                        HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String reportContent = null;
        if (body != null) {
            Object rc = body.get("reportContent");
            if (rc == null) {
                rc = body.get("reason");
            }
            reportContent = rc != null ? rc.toString() : null;
        }

        CommentVO commentVO = commentService.getCommentDetail(userId, commentId);
        com.edu.b_f_m_share.dto.ReportDTO reportDTO = new com.edu.b_f_m_share.dto.ReportDTO();
        reportDTO.setTargetType(2);
        reportDTO.setTargetId(commentId);
        reportDTO.setTargetContent(commentVO != null ? commentVO.getCommentContent() : null);
        reportDTO.setReportContent(reportContent);

        reportService.createReport(userId, reportDTO);
        return ResultVO.success("举报成功");
    }

    /**
     * 获取评论详情
     */
    @GetMapping("/detail/{commentId}")
    @ApiOperation("获取评论详情")
    public ResultVO<CommentVO> getCommentDetail(@PathVariable Long commentId,
                                                HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取评论详情，用户ID：{}，评论ID：{}", userId, commentId);

        CommentVO commentVO = commentService.getCommentDetail(userId, commentId);

        if (commentVO == null) {
            return ResultVO.fail("评论不存在");
        }

        return ResultVO.success(commentVO);
    }

    /**
     * 修改评论
     */
    @PutMapping("/update/{commentId}")
    @ApiOperation("修改评论")
    public ResultVO<CommentVO> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateDTO updateDTO,  // 改为 @RequestBody
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("修改评论，用户ID：{}，评论ID：{}，新内容：{}，新评分：{}",
                userId, commentId, updateDTO.getCommentContent(), updateDTO.getRating());

        CommentVO commentVO = commentService.updateComment(
                userId, commentId, updateDTO.getCommentContent(), updateDTO.getRating());
        return ResultVO.success(commentVO, "评论修改成功");
    }

    /**
     * 删除评论
     * 对应需求：005（删除评论）
     */
    @DeleteMapping("/delete/{commentId}")
    @ApiOperation("删除评论")
    public ResultVO<Void> deleteComment(@PathVariable Long commentId,
                                        HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("删除评论，用户ID：{}，评论ID：{}，操作类型：{}",
                userId, commentId, InteractionConstants.OP_DELETE);

        commentService.deleteComment(userId, commentId);
        return ResultVO.success(InteractionConstants.MSG_DELETE_COMMENT_SUCCESS);
    }

    /**
     * 点赞评论
     */
    @PostMapping("/like/{commentId}")
    @ApiOperation("点赞评论")
    public ResultVO<Map<String, Object>> likeComment(
            @PathVariable Long commentId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("点赞评论，用户ID：{}，评论ID：{}", userId, commentId);

        // 使用 LikeService 进行点赞
        likeService.like(userId, commentId, 1); // 1-评论类型

        Map<String, Object> result = new HashMap<>();
        result.put("liked", true);
        result.put("likeCount", likeService.getLikeCount(commentId, 1));
        result.put("commentId", commentId);

        return ResultVO.success(result, InteractionConstants.MSG_LIKE_SUCCESS);
    }

    /**
     * 取消点赞评论
     */
    @DeleteMapping("/like/{commentId}")
    @ApiOperation("取消点赞评论")
    public ResultVO<Map<String, Object>> unlikeComment(
            @PathVariable Long commentId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("取消点赞评论，用户ID：{}，评论ID：{}", userId, commentId);

        // 使用 LikeService 取消点赞
        likeService.unlike(userId, commentId, 1); // 1-评论类型

        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", likeService.getLikeCount(commentId, 1));
        result.put("commentId", commentId);

        return ResultVO.success(result, InteractionConstants.MSG_UNLIKE_SUCCESS);
    }

    /**
     * 获取回复列表
     */
    @GetMapping("/replies/{commentId}")
    @ApiOperation("获取回复列表")
    public ResultVO<Map<String, Object>> getReplies(@PathVariable Long commentId,
                                                    @Valid PageQueryDTO pageQueryDTO,
                                                    HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取回复列表，用户ID：{}，父评论ID：{}", userId, commentId);

        List<CommentVO> list = commentService.getReplies(userId, commentId, pageQueryDTO);
        Long total = commentService.getRepliesTotal(commentId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取用户发布的评论列表
     * 对应需求：008（我的评论）
     */
    @GetMapping("/user/{userId}")
    @ApiOperation("获取用户发布的评论列表")
    public ResultVO<Map<String, Object>> getUserComments(@PathVariable Long userId,
                                                         @ApiParam(value = "目标类型过滤")
                                                         @RequestParam(required = false) Integer targetType,
                                                         @Valid PageQueryDTO pageQueryDTO,
                                                         HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取用户评论列表，当前用户ID：{}，目标用户ID：{}，目标类型：{}",
                currentUserId, userId, targetType);

        List<CommentVO> list = commentService.getUserComments(currentUserId, userId, targetType, pageQueryDTO);
        Long total = commentService.getUserCommentsTotal(userId, targetType, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取我点赞的评论
     */
    @GetMapping("/my/likes")
    @ApiOperation("获取我点赞的评论")
    public ResultVO<Map<String, Object>> getMyLikedComments(@Valid PageQueryDTO pageQueryDTO,
                                                            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("获取我点赞的评论，用户ID：{}", userId);

        List<CommentVO> list = commentService.getMyLikedComments(userId, pageQueryDTO);
        Long total = commentService.getMyLikedCommentsTotal(userId, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取评论统计数据
     * 用于展示作品的平均评分、评论总数等
     */
    @GetMapping("/stats")
    @ApiOperation("获取评论统计数据")
    public ResultVO<Map<String, Object>> getCommentStats(
            @ApiParam(value = "目标类型", required = true) @RequestParam Integer targetType,
            @ApiParam(value = "目标ID", required = true) @RequestParam Long targetId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("获取评论统计数据，目标类型：{}，目标ID：{}", targetType, targetId);

        Map<String, Object> stats = commentService.getCommentStats(targetType, targetId);
        return ResultVO.success(stats);
    }

    /**
     * 获取目标类型描述（用于日志）
     */
    private String getTargetTypeDesc(Integer targetType) {
        if (targetType == null) return "未知";
        switch (targetType) {
            case 0: return "动态";
            case 1: return "图书";
            case 2: return "电影";
            case 3: return "音乐";
            default: return "其他";
        }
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
