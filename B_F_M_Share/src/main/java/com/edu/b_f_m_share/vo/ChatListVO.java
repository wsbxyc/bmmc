package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天列表视图对象（最近联系人）
 */
@Data
@ApiModel(value = "聊天列表项")
public class ChatListVO {

    @ApiModelProperty(value = "好友ID")
    private Long friendId;

    @ApiModelProperty(value = "好友用户名")
    private String friendName;

    @ApiModelProperty(value = "好友头像")
    private String friendAvatar;

    @ApiModelProperty(value = "是否在线")
    private Boolean isOnline;

    @ApiModelProperty(value = "在线状态描述")
    private String onlineStatus;

    @ApiModelProperty(value = "最后一条消息")
    private String lastMessage;

    @ApiModelProperty(value = "最后一条消息时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastMessageTime;

    @ApiModelProperty(value = "最后一条消息时间格式化（用于显示）")
    private String lastMessageTimeStr;

    @ApiModelProperty(value = "未读消息数量")
    private Integer unreadCount;
}