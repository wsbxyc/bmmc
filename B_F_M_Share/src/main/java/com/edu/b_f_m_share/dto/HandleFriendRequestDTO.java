package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 处理好友请求DTO
 */
@Data
@ApiModel(value = "处理好友请求参数")
public class HandleFriendRequestDTO {

    @NotNull(message = "请求ID不能为空")
    @ApiModelProperty(value = "请求ID", required = true, example = "1")
    private Long requestId;

    @NotNull(message = "操作类型不能为空")
    @ApiModelProperty(value = "操作类型：1-同意，2-拒绝", required = true, example = "1")
    private Integer status;
}