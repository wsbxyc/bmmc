package com.edu.b_f_m_share.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO {
    // 用户ID
    private Long id;
    // 用户名
    private String username;
    // 邮箱
    private String email;
    //头像地址
    private String avatar;
    // 住址
    private String address;
    // 生日
    private LocalDate birthday;
    //性别
    private Integer sex;
    // 个人简介
    private String intro;
    // 爱好（逗号分隔，如"读书,电影,音乐"）
    private String hobby;
    // 账户状态：0-正常，1-禁用，2-禁止发布动态
    private Integer status;
    // 禁用时长（天）
    private Integer disableDays;
    private LocalDateTime createTime;
    // 人品积分
    private Integer moralScore;
    //
    private String token;
    // 粉丝数
    private Integer fansCount;
    // 禁用结束时间
    private LocalDateTime disableEndTime;
}
