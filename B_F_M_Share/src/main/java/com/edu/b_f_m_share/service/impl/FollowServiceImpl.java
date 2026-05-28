package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.FollowMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.FollowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private final FollowMapper followMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (userId.equals(targetUserId)) {
            throw BusinessException.operateFailed("不能关注自己");
        }
        int existed = followMapper.checkFollow(userId, targetUserId);
        if (existed > 0) {
            throw BusinessException.operateFailed("已关注该用户");
        }
        followMapper.insertFollow(userId, targetUserId, LocalDateTime.now());
        userMapper.incrementFansCount(targetUserId);
        log.info("用户{}关注了用户{}", userId, targetUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        followMapper.deleteFollow(userId, targetUserId, LocalDateTime.now());
        userMapper.decrementFansCount(targetUserId);
        log.info("用户{}取消关注用户{}", userId, targetUserId);
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        return followMapper.checkFollow(userId, targetUserId) > 0;
    }

    @Override
    public Long getFansCount(Long userId) {
        return followMapper.countFans(userId);
    }

    @Override
    public Long getFollowingCount(Long userId) {
        return followMapper.countFollowing(userId);
    }
}
