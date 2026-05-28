package com.edu.b_f_m_share.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 系统用户实体
 * 支撑用户注册、登录、个人中心等所有用户相关功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // 主键ID（）
    private Long id;

    // 用户名（唯一）
    private String username;

    // 邮箱（唯一，用于登录、验证码接收）
    private String email;

    // 密码（BCrypt加密存储）
    private String password;
    //性别：0-未知 1-男 2-女（可选）
    private Integer sex;

    // 头像URL（Nginx托管路径）
    private String avatar;

    // 地址
    private String address;

    // 生日
    private LocalDate birthday;

    // 爱好（逗号分隔，如"读书,电影,音乐"）
    private String hobby;

    // 个人简介
    private String intro;
    // 粉丝数量
    private Integer fansCount;

    // 用户类型（0=普通用户，1=管理员）
    private Integer userType;

    // 禁用状态（0=正常，1=禁用）
    private Integer status;

    // 禁用结束时间
    private LocalDateTime disableEndTime;

    // 违规次数（触发禁用规则：2ⁿ⁻¹天）
    private Integer violateCount;

    // 创建时间

    private LocalDateTime createTime;

    // 更新时间
    private LocalDateTime updateTime;

    // 逻辑删除（0=未删除，1=已删除）
    private Integer isDeleted;

    // 个人信息是否对外可见（1=可见，0=不可见）
    private Integer profileVisible;

}
