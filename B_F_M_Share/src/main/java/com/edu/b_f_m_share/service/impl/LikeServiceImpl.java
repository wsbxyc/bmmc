package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.entity.Like;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.mapper.LikeMapper;
import com.edu.b_f_m_share.mapper.MomentMapper;
import com.edu.b_f_m_share.service.FriendService;
import com.edu.b_f_m_share.service.LikeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private MomentMapper momentMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private FriendService friendService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, Long targetId, Integer targetType) {
        // 1. 检查目标是否存在及权限
        checkTargetPermission(userId, targetId, targetType);

        // 2. 检查是否已经点赞
        int liked = likeMapper.checkUserLiked(userId, targetId, targetType);
        if (liked > 0) {
            throw BusinessException.likeRepeat("已经点赞过了");
        }

        // 3. 创建点赞记录（Mapper已配置ON DUPLICATE KEY UPDATE）
        Like like = Like.builder()
                .userId(userId)
                .targetId(targetId)
                .targetType(targetType)
                .likeTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        likeMapper.insert(like);

        // 4. 更新目标的点赞数
        updateTargetLikeCount(targetId, targetType);

        log.info("用户{}点赞{}-{}成功", userId, getTargetTypeName(targetType), targetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long userId, Long targetId, Integer targetType) {
        // 1. 删除点赞记录
        int deleted = likeMapper.delete(userId, targetId, targetType);
        if (deleted == 0) {
            throw BusinessException.operateFailed("尚未点赞");
        }

        // 2. 更新目标的点赞数
        updateTargetLikeCount(targetId, targetType);

        log.info("用户{}取消点赞{}-{}成功", userId, getTargetTypeName(targetType), targetId);
    }

    @Override
    public Boolean checkUserLiked(Long userId, Long targetId, Integer targetType) {
        if (userId == null) {
            return false;
        }
        return likeMapper.checkUserLiked(userId, targetId, targetType) > 0;
    }

    @Override
    public Integer getLikeCount(Long targetId, Integer targetType) {
        return likeMapper.getLikeCount(targetId, targetType);
    }

    @Override
    public List<Long> batchCheckUserLiked(Long userId, List<Long> targetIds, Integer targetType) {
        if (userId == null || targetIds == null || targetIds.isEmpty()) {
            // 修改点：使用 Collections.emptyList() 替代 List.of()
            return Collections.emptyList();
        }
        return likeMapper.batchCheckUserLiked(userId, targetIds, targetType);
    }

    /**
     * 检查目标是否存在及权限
     */
    private void checkTargetPermission(Long userId, Long targetId, Integer targetType) {
        if (targetType == 0) { // 动态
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
                    throw BusinessException.noPermission("无权点赞非好友动态");
                }
                return;
            }

            // 4. 私密动态，不允许（因为前面已经检查过是否是自己的动态）
            if (InteractionConstants.VISIBILITY_PRIVATE.equals(moment.getVisibility())) {
                throw BusinessException.noPermission("无权点赞私密动态");
            }

        } else if (targetType == 1) { // 评论
            Comment comment = commentMapper.getById(targetId);
            if (comment == null) {
                throw BusinessException.resourceNotFound("评论不存在");
            }
            // 评论的点赞权限暂不严格限制，只要评论存在即可点赞，或者可以根据需求限制
        }
    }

    /**
     * 更新目标的点赞数
     */
    private void updateTargetLikeCount(Long targetId, Integer targetType) {
        int likeCount = likeMapper.getLikeCount(targetId, targetType);

        if (targetType == 0) { // 动态
            momentMapper.updateLikeCount(targetId, likeCount);
        } else if (targetType == 1) { // 评论
            commentMapper.updateLikeCount(targetId, likeCount);
        }
    }

    /**
     * 获取目标类型名称
     */
    private String getTargetTypeName(Integer targetType) {
        return targetType == 0 ? "动态" : "评论";
    }
    @Override
    public List<Long> getUserLikedTargetIds(Long userId, Integer targetType, int pageNum, int pageSize) {
        if (userId == null) {
            return new ArrayList<>();
        }
        int offset = (pageNum - 1) * pageSize;
        return likeMapper.getUserLikedTargetIds(userId, targetType, offset, pageSize);
    }

    @Override
    public Long getUserLikedTotal(Long userId, Integer targetType) {
        if (userId == null) {
            return 0L;
        }
        return likeMapper.getUserLikedTotal(userId, targetType);
    }
}