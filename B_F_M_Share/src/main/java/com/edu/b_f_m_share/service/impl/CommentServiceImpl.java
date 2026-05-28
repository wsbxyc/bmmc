package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.entity.Like;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.mapper.LikeMapper;
import com.edu.b_f_m_share.mapper.MomentMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.BookService;
import com.edu.b_f_m_share.service.FilmService;
import com.edu.b_f_m_share.service.FriendService;
import com.edu.b_f_m_share.service.LikeService;
import com.edu.b_f_m_share.service.MusicService;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.util.BeanCopyUtils;
import com.edu.b_f_m_share.vo.BookVO;
import com.edu.b_f_m_share.vo.FilmVO;
import com.edu.b_f_m_share.vo.MusicVO;
import com.edu.b_f_m_share.vo.CommentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.edu.b_f_m_share.constant.ViolationTipsConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.util.ViolationWordUtils;
import java.text.MessageFormat;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 评论服务实现类
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private MomentMapper momentMapper;

    @Autowired
    private LikeService likeService;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private UserMapper userMapper;  // 添加UserMapper

    @Autowired
    @org.springframework.context.annotation.Lazy
    private BookService bookService;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private FilmService filmService;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private MusicService musicService;

    @Autowired
    private FriendService friendService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO publishComment(CommentDTO commentDTO) {
        // 1. 参数校验
        if (commentDTO.getUserId() == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (commentDTO.getTargetType() == null) {
            throw BusinessException.paramError("目标类型不能为空");
        }
        if (commentDTO.getTargetId() == null) {
            throw BusinessException.paramError("目标ID不能为空");
        }
        // 允许只评分不写评论，所以这里不检查评论内容是否为空
        // if (commentDTO.getCommentContent() == null || commentDTO.getCommentContent().trim().isEmpty()) {
        //     throw BusinessException.paramError("评论内容不能为空");
        // }

        // 检查权限
        checkPermission(commentDTO.getUserId(), commentDTO.getTargetId(), commentDTO.getTargetType());

        // 违禁词检测
        String content = commentDTO.getCommentContent();
        boolean hasViolation = ViolationWordUtils.containsViolation(content);
        String violationWords = hasViolation ? ViolationWordUtils.extractViolationWords(content) : null;
        Integer auditStatus = hasViolation ? 0 : 1; // 0=待审核，1=已通过

        // 2. 构建评论实体
        log.info("构建评论实体，commentDTO.getImages(): {}", commentDTO.getImages());
        Comment comment = Comment.builder()
                .targetType(commentDTO.getTargetType())
                .targetId(commentDTO.getTargetId())
                .userId(commentDTO.getUserId())
                .content(content)
                .images(commentDTO.getImages())
                .rating(commentDTO.getRating())
                .replyCommentId(commentDTO.getReplyCommentId() != null ? commentDTO.getReplyCommentId() : 0L)
                .replyUserId(commentDTO.getReplyCommentId() != null && commentDTO.getReplyCommentId() > 0 ?
                        getReplyUserId(commentDTO.getReplyCommentId()) : null)
                .likeCount(0)
                .replyCount(0)
                .status(1) // 正常状态
                .syncToMoment(commentDTO.getSyncToMoment() != null && commentDTO.getSyncToMoment() ? 1 : 0)
                .auditStatus(auditStatus)
                .violationWords(violationWords)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        // 3. 保存评论
        log.info("保存评论前，images：{}", comment.getImages());
        commentMapper.insert(comment);
        log.info("评论保存成功，评论ID：{}，images：{}", comment.getId(), comment.getImages());

        // 如果是违规待审核，不进行后续操作（如同步动态、更新统计），或者视需求而定。
        // 通常待审核的内容不应出现在统计中，也不应同步到动态。
        if (hasViolation) {
            // 返回待审核提示
            // 同样，这里不抛异常，而是让前端根据返回结果判断
            // 但如果前端没有处理 auditStatus，用户可能以为发布成功了但看不到。
            // 鉴于题目要求 "返回友好提示"，我们可以让VO携带状态。
            return convertToVO(comment, commentDTO.getUserId());
        }

        // 4. 如果同步到动态，创建动态记录
        if (comment.getSyncToMoment() == 1) {
            createMomentFromComment(comment, commentDTO.getMomentVisibility());
        }

        // 5. 更新对应实体的评论数和评分
        updateTargetStats(comment);

        // 6. 返回VO
        return convertToVO(comment, commentDTO.getUserId());
    }

    /**
     * 检查权限
     */
    private void checkPermission(Long userId, Long targetId, Integer targetType) {
        // 目前只对动态进行权限检查
        if (targetType != 0) {
            return;
        }

        Moment moment = momentMapper.getById(targetId);
        if (moment == null) {
            throw BusinessException.resourceNotFound("动态不存在");
        }

        // 1. 自己的动态，允许
        if (moment.getUserId().equals(userId)) {
            return;
        }

        // 2. 公开动态，允许
        if (InteractionConstants.VISIBILITY_PUBLIC.equals(moment.getVisibility())) {
            return;
        }

        // 3. 好友可见动态，检查好友关系
        if (InteractionConstants.VISIBILITY_FRIEND.equals(moment.getVisibility())) {
            if (!friendService.checkIsFriend(userId, moment.getUserId())) {
                throw BusinessException.noPermission("无权评论非好友动态");
            }
            return;
        }

        // 4. 私密动态，不允许（因为前面已经检查过是否是自己的动态）
        if (InteractionConstants.VISIBILITY_PRIVATE.equals(moment.getVisibility())) {
            throw BusinessException.noPermission("无权评论私密动态");
        }
    }

    /**
     * 从评论创建动态 - 根据Moment实体类完善
     */
    private void createMomentFromComment(Comment comment, Integer visibility) {
        try {
            // 获取目标名称
            String targetName = getTargetName(comment.getTargetType(), comment.getTargetId());

            // 构建动态内容
            StringBuilder contentBuilder = new StringBuilder();
            contentBuilder.append(getActionText(comment.getTargetType()))
                    .append("《").append(targetName).append("》");

            if (comment.getRating() != null) {
                // 将10分制转换为5星显示
                int starRating = (int) Math.ceil(comment.getRating() / 2.0);
                contentBuilder.append("，评分").append(starRating).append("星");
            }

            if (comment.getContent() != null && !comment.getContent().isEmpty()) {
                contentBuilder.append("：").append(comment.getContent());
            }

            Moment moment = Moment.builder()
                    .userId(comment.getUserId())
                    .content(contentBuilder.toString())
                    .images(null)  // 评论没有图片
                    .visibility(visibility != null ? visibility : 0) // 默认所有人可见
                    .likeCount(0)
                    .commentCount(0)
                    .collectCount(0)
                    .publishTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .auditStatus(1) // 设置为已审核通过，否则动态广场看不到
                    .isDeleted(0)
                    .build();

            momentMapper.insert(moment);
            log.info("从评论创建动态成功，评论ID：{}，动态ID：{}，动态内容：{}",
                    comment.getId(), moment.getId(), contentBuilder.toString());
        } catch (Exception e) {
            log.error("从评论创建动态失败，评论ID：{}", comment.getId(), e);
        }
    }

    /**
     * 获取目标名称 - 根据不同类型查询对应服务
     */
    private String getTargetName(Integer targetType, Long targetId) {
        try {
            switch (targetType) {
                case 1: // 图书
                    BookVO book = bookService.getBookDetail(null, targetId);
                    return book != null ? book.getBookName() : "未知图书";
                case 2: // 电影
                    FilmVO film = filmService.getFilmDetail(null, targetId);
                    return film != null ? film.getFilmName() : "未知电影";
                case 3: // 音乐
                    MusicVO music = musicService.getMusicDetail(null, targetId);
                    return music != null ? music.getMusicName() : "未知音乐";
                default:
                    return "未知内容";
            }
        } catch (Exception e) {
            log.warn("获取目标名称失败，targetType：{}，targetId：{}", targetType, targetId, e);
            return "未知内容";
        }
    }

    /**
     * 获取动作文本
     */
    private String getActionText(Integer targetType) {
        switch (targetType) {
            case 1: return "评价了图书";
            case 2: return "评价了电影";
            case 3: return "评价了音乐";
            default: return "发布了评价";
        }
    }

    /**
     * 获取回复的目标用户ID
     */
    private Long getReplyUserId(Long replyCommentId) {
        if (replyCommentId == null || replyCommentId == 0) {
            return null;
        }
        Comment parentComment = commentMapper.getById(replyCommentId);
        return parentComment != null ? parentComment.getUserId() : null;
    }

    /**
     * 更新目标实体的统计信息（评论数、平均分）
     */
    private void updateTargetStats(Comment comment) {
        try {
            switch (comment.getTargetType()) {
                case 1: // 图书
                    // 更新图书评论数
                    bookService.updateBookCommentCount(comment.getTargetId(), 1);
                    // 更新图书平均分
                    bookService.updateBookAverageScore(comment.getTargetId());
                    log.info("更新图书统计信息，图书ID：{}", comment.getTargetId());
                    break;
                case 2: // 电影
                    // 更新电影评论数
                    filmService.updateFilmCommentCount(comment.getTargetId(), 1);
                    // 更新电影平均分
                    filmService.updateFilmAverageScore(comment.getTargetId());
                    log.info("更新电影统计信息，电影ID：{}", comment.getTargetId());
                    break;
                case 3: // 音乐
                    // 更新音乐评论数
                    musicService.updateMusicCommentCount(comment.getTargetId(), 1);
                    // 更新音乐平均分
                    musicService.updateMusicAverageScore(comment.getTargetId());
                    log.info("更新音乐统计信息，音乐ID：{}", comment.getTargetId());
                    break;
                case 0: // 动态
                    momentMapper.incrementCommentCount(comment.getTargetId());
                    log.info("更新动态评论数，动态ID：{}", comment.getTargetId());
                    break;
            }
        } catch (Exception e) {
            log.error("更新目标实体统计信息失败，targetType：{}，targetId：{}",
                    comment.getTargetType(), comment.getTargetId(), e);
        }
    }

    @Override
    public List<CommentVO> getCommentList(Long userId, Integer targetType, Long targetId, PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String orderBy = pageQueryDTO.getSortType() == 0 ? "create_time DESC" : "like_count DESC, create_time DESC";

        List<Comment> comments = commentMapper.getMainComments(targetType, targetId, offset,
                pageQueryDTO.getPageSize(), orderBy);
        
        log.info("查询到 {} 条评论", comments.size());
        for (Comment c : comments) {
            log.info("评论ID: {}, images: {}", c.getId(), c.getImages());
        }

        List<CommentVO> commentVOS = convertToVOList(userId, comments);

        // 填充子评论（回复）
        if (!commentVOS.isEmpty()) {
            for (CommentVO vo : commentVOS) {
                // 递归获取所有子评论并扁平化
                vo.setReplies(getFlattenedReplies(vo.getCommentId(), userId));
            }
        }

        return commentVOS;
    }

    /**
     * 递归获取所有子评论（扁平化结构）
     */
    private List<CommentVO> getFlattenedReplies(Long parentId, Long userId) {
        // 获取直接子评论
        List<Comment> children = commentMapper.getReplies(parentId, 0, 100, "create_time ASC");
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        List<CommentVO> childVOs = convertToVOList(userId, children);
        List<CommentVO> allDescendants = new ArrayList<>();

        for (CommentVO child : childVOs) {
            allDescendants.add(child);
            // 递归获取下一级
            allDescendants.addAll(getFlattenedReplies(child.getCommentId(), userId));
        }

        return allDescendants;
    }

    @Override
    public Long getCommentTotal(Integer targetType, Long targetId, PageQueryDTO pageQueryDTO) {
        return commentMapper.getMainCommentTotal(targetType, targetId);
    }

    @Override
    public CommentVO getCommentDetail(Long userId, Long commentId) {
        Comment comment = commentMapper.getById(commentId);
        if (comment == null) {
            throw BusinessException.resourceNotFound("评论不存在");
        }
        return convertToVO(comment, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO updateComment(Long userId, Long commentId, String content, Integer rating) {
        Comment comment = commentMapper.getById(commentId);
        if (comment == null) {
            throw BusinessException.resourceNotFound("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw BusinessException.noPermission("无权修改他人评论");
        }

        comment.setContent(content);
        comment.setRating(rating);
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.update(comment);

        return convertToVO(comment, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentMapper.getById(commentId);
        if (comment == null) {
            throw BusinessException.resourceNotFound("评论不存在");
        }

        // 检查权限：只有评论发布者或者动态发布者可以删除
        boolean hasPermission = false;
        if (comment.getUserId().equals(userId)) {
            hasPermission = true;
        } else {
            // 如果是动态评论，检查是否是动态的主人
            if (comment.getTargetType() == 0) {
                Moment moment = momentMapper.getById(comment.getTargetId());
                if (moment != null && moment.getUserId().equals(userId)) {
                    hasPermission = true;
                }
            }
        }

        if (!hasPermission) {
            throw BusinessException.noPermission("无权删除该评论");
        }

        Integer targetType = comment.getTargetType();
        Long targetId = comment.getTargetId();

        commentMapper.delete(commentId);
        commentMapper.deleteReplies(commentId);

        // 根据评论类型更新对应目标的评论数
        if (targetType == 0) {
            // 动态评论
            momentMapper.decrementCommentCount(targetId);
        } else if (targetType == 1) {
            // 图书评论
            bookService.updateBookCommentCount(targetId, -1);
            bookService.updateBookAverageScore(targetId);
        } else if (targetType == 2) {
            // 电影评论
            filmService.updateFilmCommentCount(targetId, -1);
            filmService.updateFilmAverageScore(targetId);
        } else if (targetType == 3) {
            // 音乐评论
            musicService.updateMusicCommentCount(targetId, -1);
            musicService.updateMusicAverageScore(targetId);
        }

        // 清除对应缓存
        clearCommentCache(targetType, targetId);
    }

    /**
     * 清除评论相关缓存
     */
    private void clearCommentCache(Integer targetType, Long targetId) {
        if (targetType == null || targetId == null) {
            return;
        }

        String cachePattern = null;
        switch (targetType) {
            case 1: // 图书
                cachePattern = RedisConstant.BOOK_COMMENT_PREFIX + targetId + ":*";
                break;
            case 2: // 电影
                cachePattern = RedisConstant.FILM_COMMENT_PREFIX + targetId + ":*";
                break;
            case 3: // 音乐
                cachePattern = RedisConstant.MUSIC_COMMENT_PREFIX + targetId + ":*";
                break;
            default:
                return;
        }

        try {
            Set<String> keys = stringRedisTemplate.keys(cachePattern);
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
                log.info("清除评论缓存成功，pattern：{}，keys：{}", cachePattern, keys);
            }
        } catch (Exception e) {
            log.error("清除评论缓存失败，pattern：{}", cachePattern, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long userId, Long commentId) {
        Comment comment = commentMapper.getById(commentId);
        if (comment == null) {
            throw BusinessException.resourceNotFound("评论不存在");
        }

        int liked = likeMapper.checkUserLiked(userId, commentId, 1);
        if (liked > 0) {
            throw BusinessException.likeRepeat("已经点赞过了");
        }

        Like like = Like.builder()
                .userId(userId)
                .targetId(commentId)
                .targetType(1)
                .likeTime(LocalDateTime.now())
                .isDeleted(0)
                .build();

        likeMapper.insert(like);

        int likeCount = likeMapper.getLikeCount(commentId, 1);
        commentMapper.updateLikeCount(commentId, likeCount);

        log.info("用户{}点赞评论{}成功", userId, commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Long userId, Long commentId) {
        Comment comment = commentMapper.getById(commentId);
        if (comment == null) {
            throw BusinessException.resourceNotFound("评论不存在");
        }

        int deleted = likeMapper.delete(userId, commentId, 1);
        if (deleted == 0) {
            throw BusinessException.operateFailed("尚未点赞");
        }

        int likeCount = likeMapper.getLikeCount(commentId, 1);
        commentMapper.updateLikeCount(commentId, likeCount);

        log.info("用户{}取消点赞评论{}成功", userId, commentId);
    }

    @Override
    public Boolean checkUserLiked(Long userId, Long commentId) {
        return likeService.checkUserLiked(userId, commentId, 1);
    }

    @Override
    public List<CommentVO> getReplies(Long userId, Long parentId, PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String orderBy = "create_time ASC";

        List<Comment> replies = commentMapper.getReplies(parentId, offset, pageQueryDTO.getPageSize(), orderBy);

        return convertToVOList(userId, replies);
    }

    @Override
    public Long getRepliesTotal(Long parentId, PageQueryDTO pageQueryDTO) {
        return commentMapper.getRepliesTotal(parentId);
    }

    @Override
    public List<CommentVO> getUserComments(Long currentUserId, Long targetUserId, Integer targetType, PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String orderBy = "create_time DESC";

        List<Comment> comments = commentMapper.getUserComments(targetUserId, targetType, offset,
                pageQueryDTO.getPageSize(), orderBy);

        return convertToVOList(currentUserId, comments);
    }

    @Override
    public Long getUserCommentsTotal(Long userId, Integer targetType, PageQueryDTO pageQueryDTO) {
        return commentMapper.getUserCommentsTotal(userId, targetType);
    }

    @Override
    public List<CommentVO> getMyLikedComments(Long userId, PageQueryDTO pageQueryDTO) {
        log.info("获取用户点赞的评论，用户ID：{}", userId);

        List<Long> commentIds = likeService.getUserLikedTargetIds(
                userId,
                1,
                pageQueryDTO.getPageNum(),
                pageQueryDTO.getPageSize()
        );

        if (commentIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Comment> comments = commentMapper.getCommentListByIds(commentIds);
        return convertToVOList(userId, comments);
    }

    @Override
    public Long getMyLikedCommentsTotal(Long userId, PageQueryDTO pageQueryDTO) {
        return likeService.getUserLikedTotal(userId, 1);
    }

    @Override
    public Map<String, Object> getCommentStats(Integer targetType, Long targetId) {
        Map<String, Object> stats = new HashMap<>();

        Double avgRating = commentMapper.getAverageRating(targetType, targetId);
        stats.put("averageRating", avgRating != null ? avgRating : 0.0);

        List<Map<String, Object>> distribution = commentMapper.getRatingDistribution(targetType, targetId);
        stats.put("ratingDistribution", distribution != null ? distribution : new ArrayList<>());

        Long totalCount = commentMapper.getMainCommentTotal(targetType, targetId);
        stats.put("totalCount", totalCount);

        return stats;
    }

    /**
     * 将Comment实体转换为CommentVO
     */
    private CommentVO convertToVO(Comment comment, Long currentUserId) {
        if (comment == null) {
            return null;
        }

        // 获取用户名和头像
        String username = userMapper.getUsernameById(comment.getUserId());
        String avatar = userMapper.getAvatarById(comment.getUserId());

        // 获取回复用户名（如果有）
        String replyUsername = null;
        if (comment.getReplyUserId() != null && comment.getReplyUserId() > 0) {
            replyUsername = userMapper.getUsernameById(comment.getReplyUserId());
        }

        // 检查是否点赞
        boolean isLiked = currentUserId != null &&
                likeService.checkUserLiked(currentUserId, comment.getId(), 1);

        log.info("convertToVO - commentId: {}, images: {}", comment.getId(), comment.getImages());
        CommentVO vo = CommentVO.builder()
                .commentId(comment.getId())
                .targetType(comment.getTargetType())
                .targetId(comment.getTargetId())
                .targetName(getTargetName(comment.getTargetType(), comment.getTargetId()))
                .targetCover(null) // 需要根据目标类型获取封面
                .userId(comment.getUserId())
                .username(username)
                .userAvatar(avatar)
                .commentContent(comment.getContent())  // ✅ 注意这里
                .images(comment.getImages())
                .rating(comment.getRating())
                .replyCommentId(comment.getReplyCommentId())
                .replyUsername(replyUsername)
                .commentTime(comment.getCreateTime())
                .likeCount(comment.getLikeCount() != null ? comment.getLikeCount() : 0)
                .replyCount(comment.getReplyCount() != null ? comment.getReplyCount() : 0)
                .isLiked(isLiked)
                .canDelete(currentUserId != null && currentUserId.equals(comment.getUserId()))
                .auditStatus(comment.getAuditStatus())
                .replies(new ArrayList<>())
                .build();
        log.info("convertToVO 完成 - commentId: {}, vo.images: {}", comment.getId(), vo.getImages());
        return vo;
    }

    /**
     * 批量转换评论列表为VO
     */
    private List<CommentVO> convertToVOList(Long userId, List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return new ArrayList<>();
        }

        return comments.stream()
                .map(comment -> convertToVO(comment, userId))
                .collect(Collectors.toList());
    }
}