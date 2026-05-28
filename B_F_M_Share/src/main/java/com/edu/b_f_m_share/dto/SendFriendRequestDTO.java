package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发送好友请求DTO
 */
@Data
@ApiModel(value = "发送好友请求参数")
public class SendFriendRequestDTO {

    @NotNull(message = "对方用户ID不能为空")
    @ApiModelProperty(value = "对方用户ID", required = true, example = "2")
    private Long toUserId;

    @ApiModelProperty(value = "申请留言", example = "你好，想加你为好友")
    private String message;
}