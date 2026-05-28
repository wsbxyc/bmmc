package com.edu.b_f_m_share.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员登录返回VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminVO {
    private Long id;
    private String username;
    private String avatar;
    private String token;
}
