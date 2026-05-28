package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 管理员登录DTO
 */
@Data
@ApiModel(description = "管理员登录参数")
public class AdminLoginDTO {

    @ApiModelProperty(value = "邮箱/账号", required = true)
    @NotBlank(message = "账号不能为空")
    private String account;

    @ApiModelProperty(value = "密码", required = true)
    @NotBlank(message = "密码不能为空")
    private String password;
}
