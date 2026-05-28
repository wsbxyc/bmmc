package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.vo.UserSimpleVO;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户表Mapper接口（适配UserServiceImpl的核心数据库操作）
 * 基于MyBatis注解实现，也可替换为XML映射
 */
@Mapper
public interface UserMapper {

    /**
     * 根据邮箱号查询邮箱是否可注册
     * @param email
     * @return
     */
    User getByEmail(String email);

    /**
     * 检查用户名是否已存在
     * @param username
     * @return
     */
    User getByUsername(String username);

    /**
     * 创建用户
     * @param user
     */
    void insert(User user);

    /**
     * 根据用户ID查询个人中心信息
     * @param id
     * @return
     */
    User getById(Long id);

    /**
     * 更新用户信息
     * @param user
     */
    int update(User user);

    /**
     * 专门更新密码的方法
     * @param id 用户ID
     * @param password 加密后的新密码
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id,
                       @Param("password") String password,
                       @Param("updateTime") LocalDateTime updateTime);

    /**
     * 根据用户ID获取用户名
     * @param id 用户ID
     * @return 用户名
     */
    @Select("SELECT username FROM user WHERE id = #{id}")
    String getUsernameById(@Param("id") Long id);

    /**
     * 根据用户ID获取用户头像
     * @param id 用户ID
     * @return 头像URL
     */
    @Select("SELECT avatar FROM user WHERE id = #{id}")
    String getAvatarById(@Param("id") Long id);
    // ========== 粉丝数量维护 ==========
    @Update("UPDATE user SET fans_count = IFNULL(fans_count,0) + 1, update_time = NOW() WHERE id = #{userId}")
    int incrementFansCount(@Param("userId") Long userId);

    @Update("UPDATE user SET fans_count = GREATEST(IFNULL(fans_count,0) - 1, 0), update_time = NOW() WHERE id = #{userId}")
    int decrementFansCount(@Param("userId") Long userId);
//    // ========== 搜索相关 ==========
//    List<String> selectSuggestionsByKeyword(@Param("keyword") String keyword,
//                                            @Param("limit") int limit);
//
//    List<UserSimpleVO> searchUsers(@Param("keyword") String keyword,
//                                   @Param("userId") Long userId,
//                                   @Param("offset") int offset,
//                                   @Param("limit") int limit);
//
//    Long countSearchUsers(@Param("keyword") String keyword);

}
