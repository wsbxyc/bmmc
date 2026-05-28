package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.CommentVO;

import java.util.List;
import java.util.Map;

/**
 * 评论服务接口
 * 支持动态、图书、电影、音乐等各类目标的评论功能
 */
public interface CommentService {

    /**
     * 发布评论
     * @param commentDTO 评论DTO
     * @return 评论VO
     */
    CommentVO publishComment(CommentDTO commentDTO);

    /**
     * 获取评论列表
     * @param userId 当前用户ID
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @param pageQueryDTO 分页查询参数
     * @return 评论列表
     */
    List<CommentVO> getCommentList(Long userId, Integer targetType, Long targetId, PageQueryDTO pageQueryDTO);

    /**
     * 获取评论总数
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @param pageQueryDTO 分页查询参数
     * @return 评论总数
     */
    Long getCommentTotal(Integer targetType, Long targetId, PageQueryDTO pageQueryDTO);

    /**
     * 获取评论详情
     * @param userId 当前用户ID
     * @param commentId 评论ID
     * @return 评论VO
     */
    CommentVO getCommentDetail(Long userId, Long commentId);

    /**
     * 修改评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @param content 新内容
     * @param rating 新评分
     * @return 更新后的评论VO
     */
    CommentVO updateComment(Long userId, Long commentId, String content, Integer rating);

    /**
     * 删除评论
     * @param userId 用户ID
     * @param commentId 评论ID
     */
    void deleteComment(Long userId, Long commentId);

    /**
     * 点赞评论
     * @param userId 用户ID
     * @param commentId 评论ID
     */
    void likeComment(Long userId, Long commentId);

    /**
     * 取消点赞
     * @param userId 用户ID
     * @param commentId 评论ID
     */
    void unlikeComment(Long userId, Long commentId);

    /**
     * 检查用户是否点赞
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 是否点赞
     */
    Boolean checkUserLiked(Long userId, Long commentId);

    /**
     * 获取回复列表
     * @param userId 当前用户ID
     * @param parentId 父评论ID
     * @param pageQueryDTO 分页查询参数
     * @return 回复列表
     */
    List<CommentVO> getReplies(Long userId, Long parentId, PageQueryDTO pageQueryDTO);

    /**
     * 获取回复总数
     * @param parentId 父评论ID
     * @param pageQueryDTO 分页查询参数
     * @return 回复总数
     */
    Long getRepliesTotal(Long parentId, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户发布的评论列表
     * @param currentUserId 当前用户ID
     * @param targetUserId 目标用户ID
     * @param targetType 目标类型过滤
     * @param pageQueryDTO 分页查询参数
     * @return 评论列表
     */
    List<CommentVO> getUserComments(Long currentUserId, Long targetUserId, Integer targetType, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户发布的评论总数
     * @param userId 用户ID
     * @param targetType 目标类型过滤
     * @param pageQueryDTO 分页查询参数
     * @return 评论总数
     */
    Long getUserCommentsTotal(Long userId, Integer targetType, PageQueryDTO pageQueryDTO);

    /**
     * 获取我点赞的评论
     * @param userId 用户ID
     * @param pageQueryDTO 分页查询参数
     * @return 评论列表
     */
    List<CommentVO> getMyLikedComments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我点赞的评论总数
     * @param userId 用户ID
     * @param pageQueryDTO 分页查询参数
     * @return 评论总数
     */
    Long getMyLikedCommentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取评论统计数据
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 统计数据（平均评分、评论总数等）
     */
    Map<String, Object> getCommentStats(Integer targetType, Long targetId);
}