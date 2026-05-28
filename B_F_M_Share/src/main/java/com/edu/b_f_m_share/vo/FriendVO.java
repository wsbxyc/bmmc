package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友信息VO
 */
@Data
@ApiModel(value = "好友信息")
public class FriendVO {

    @ApiModelProperty(value = "好友ID")
    private Long id;

    @ApiModelProperty(value = "用户名")
    private String username;


    @ApiModelProperty(value = "头像URL")
    private String avatar;

    @ApiModelProperty(value = "个人简介")
    private String bio;

    @ApiModelProperty(value = "备注名称")
    private String remark;

    @ApiModelProperty(value = "是否在线")
    private Boolean isOnline;

    @ApiModelProperty(value = "在线状态描述")
    private String onlineStatus;

    @ApiModelProperty(value = "是否拉黑")
    private Boolean isBlocked;

    @ApiModelProperty(value = "成为好友时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime friendTime;

    @ApiModelProperty(value = "最后聊天时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastChatTime;

    @ApiModelProperty(value = "未读消息数")
    private Integer unreadCount;
}