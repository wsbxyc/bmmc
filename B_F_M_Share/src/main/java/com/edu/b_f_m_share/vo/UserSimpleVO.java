package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户简单视图对象（用于搜索结果列表）
 */
@Data
@ApiModel(value = "用户简略信息")
public class UserSimpleVO {

    @ApiModelProperty(value = "用户ID")
    private Long id;

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "昵称")
    private String nickname;

    @ApiModelProperty(value = "头像URL")
    private String avatar;

    @ApiModelProperty(value = "个人简介")
    private String bio;

    @ApiModelProperty(value = "粉丝数")
    private Integer fansCount;

    @ApiModelProperty(value = "是否关注")
    private Boolean isFollowed;
    // ========== 好友相关字段（用于好友搜索） ==========

    @ApiModelProperty(value = "是否是好友")
    private Boolean isFriend;

    @ApiModelProperty(value = "是否有待处理的好友请求")
    private Boolean hasPendingRequest;

    @ApiModelProperty(value = "好友关系状态描述")
    private String friendStatusDesc;
}