package com.edu.b_f_m_share.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 修改密码DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPasswordUpdateDTO {

    // 用户ID（登录态获取）
    private Long id;
    // 原密码
    private String oldPassword;
    // 新密码
    private String newPassword;
    //邮箱
    private String email;
    // 邮箱验证码
    private String emailCode;
}
