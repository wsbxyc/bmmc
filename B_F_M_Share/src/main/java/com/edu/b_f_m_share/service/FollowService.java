package com.edu.b_f_m_share.service;

public interface FollowService {
    void follow(Long userId, Long targetUserId);
    void unfollow(Long userId, Long targetUserId);
    boolean isFollowing(Long userId, Long targetUserId);
    Long getFansCount(Long userId);
    Long getFollowingCount(Long userId);
}
