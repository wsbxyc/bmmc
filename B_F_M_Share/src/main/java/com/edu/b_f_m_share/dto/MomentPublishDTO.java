package com.edu.b_f_m_share.dto;

import com.edu.b_f_m_share.constant.InteractionConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发布动态DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "发布动态参数")
public class MomentPublishDTO {

    // 用户ID（登录态获取）
    @ApiModelProperty(hidden = true)
    private Long id;

    // 动态内容
    @NotBlank(message = "动态内容不能为空")
    @ApiModelProperty(value = "动态内容", required = true, example = "今天天气真好！")
    private String content;

    // 动态图片（多个用逗号分隔）
    @ApiModelProperty(value = "动态图片（多个用逗号分隔）", example = "image1.jpg,image2.jpg")
    private String images;

    /**
     * 动态可见性：
     * 0-所有人可见
     * 1-好友可见
     * 2-仅自己可见
     */
    @NotNull(message = "可见性不能为空")
    @ApiModelProperty(value = "可见性：0-所有人可见，1-好友可见，2-仅自己可见", required = true, example = "0")
    private Integer visibility = InteractionConstants.VISIBILITY_PUBLIC;

    /**
     * 获取操作类型
     */
    public Integer getOperateType() {
        return InteractionConstants.OP_PUBLISH;
    }

    /**
     * 判断是否为所有人可见
     */
    public boolean isPublic() {
        return InteractionConstants.VISIBILITY_PUBLIC.equals(visibility);
    }

    /**
     * 判断是否为好友可见
     */
    public boolean isFriendOnly() {
        return InteractionConstants.VISIBILITY_FRIEND.equals(visibility);
    }

    /**
     * 判断是否为仅自己可见
     */
    public boolean isPrivate() {
        return InteractionConstants.VISIBILITY_PRIVATE.equals(visibility);
    }

    /**
     * 获取可见性描述
     */
    public String getVisibilityDesc() {
        switch (visibility) {
            case 0: return "所有人可见";
            case 1: return "好友可见";
            case 2: return "仅自己可见";
            default: return "未知";
        }
    }
}