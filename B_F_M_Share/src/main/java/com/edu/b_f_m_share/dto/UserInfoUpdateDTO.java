package com.edu.b_f_m_share.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Pattern;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户信息修改DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoUpdateDTO {
    // 用户ID（登录态获取）
    private Long id;
    // 新用户名
    private String username;
    // 新住址
    private String address;
    // 新生日
    private LocalDate birthday;

    // 头像URL（可选）
    private String avatar;
    //爱好
    private String hobby;

    // 性别：0-未知 1-男 2-女（可选）
    private Integer sex;

    // 简介，签名
    private String intro;

    //足迹权限：0-私有 1-仅好友可见 2-公开（可选）
    private Integer footprintPermission;
}