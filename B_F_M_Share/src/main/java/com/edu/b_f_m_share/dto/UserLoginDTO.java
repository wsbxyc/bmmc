package com.edu.b_f_m_share.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 用户登录DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDTO {
    // 邮箱
    private String email;
    // 密码
    private String password;
    // 验证码
    private String emailCode;
}