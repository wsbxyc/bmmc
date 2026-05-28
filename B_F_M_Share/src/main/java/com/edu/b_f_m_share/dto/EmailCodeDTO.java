package com.edu.b_f_m_share.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 邮箱验证码DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailCodeDTO {
    // 邮箱
    private String email;
    // 验证码类型：0-注册，1-修改密码
    private Integer codeType;
}
