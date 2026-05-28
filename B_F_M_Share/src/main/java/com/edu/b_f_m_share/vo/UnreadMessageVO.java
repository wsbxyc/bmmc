package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 未读消息视图对象
 */
@Data
@ApiModel(value = "未读消息统计")
public class UnreadMessageVO {

    @ApiModelProperty(value = "总未读数量")
    private Integer totalUnread;

    @ApiModelProperty(value = "各好友未读数量（key:好友ID, value:未读数）")
    private Map<Long, Integer> unreadCounts;
}