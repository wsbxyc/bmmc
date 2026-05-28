package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel("点赞信息")
public class LikeVO {

    @ApiModelProperty("点赞ID")
    private Long id;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("用户头像")
    private String userAvatar;

    @ApiModelProperty("目标ID")
    private Long targetId;

    @ApiModelProperty("目标类型：0-动态，1-评论")
    private Integer targetType;

    @ApiModelProperty("目标名称")
    private String targetName;

    @ApiModelProperty("目标内容")
    private String targetContent;

    @ApiModelProperty("点赞时间")
    private LocalDateTime likeTime;
}