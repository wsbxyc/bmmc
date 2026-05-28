package com.edu.b_f_m_share.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Pattern;

/**
 * 用户注册DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterDTO {    // 用户名
    private String username;
    // 密码
    private String password;
    // 邮箱
    private String email;
    // 邮箱验证码（用户提交时）
    private String emailCode;
}