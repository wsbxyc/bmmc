package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface FollowMapper {
    void insertFollow(@Param("userId") Long userId,
                      @Param("followingId") Long followingId,
                      @Param("now") LocalDateTime now);

    void deleteFollow(@Param("userId") Long userId,
                      @Param("followingId") Long followingId,
                      @Param("now") LocalDateTime now);

    int checkFollow(@Param("userId") Long userId,
                    @Param("followingId") Long followingId);

    Long countFans(@Param("userId") Long userId);

    Long countFollowing(@Param("userId") Long userId);

    List<Long> selectFansIds(@Param("userId") Long userId,
                             @Param("offset") int offset,
                             @Param("limit") int limit);
}
