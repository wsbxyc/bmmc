package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 在线状态视图对象
 */
@Data
@ApiModel(value = "在线状态")
public class OnlineStatusVO {

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "是否在线")
    private Boolean isOnline;

    @ApiModelProperty(value = "在线状态描述")
    private String onlineStatus;

    @ApiModelProperty(value = "最后活跃时间")
    private String lastActiveTime;
}