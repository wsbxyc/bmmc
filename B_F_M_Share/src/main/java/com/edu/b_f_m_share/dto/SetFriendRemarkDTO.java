package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 设置好友备注DTO
 */
@Data
@ApiModel(value = "设置好友备注参数")
public class SetFriendRemarkDTO {

    @NotNull(message = "好友ID不能为空")
    @ApiModelProperty(value = "好友ID", required = true, example = "2")
    private Long friendId;

    @ApiModelProperty(value = "备注名称", example = "张三")
    private String remark;
}