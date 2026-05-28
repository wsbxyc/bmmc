package com.edu.b_f_m_share.dto;

import com.edu.b_f_m_share.constant.InteractionConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 动态互动操作DTO（点赞/收藏）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "动态互动操作参数")
public class MomentOperateDTO {

    // 用户ID（登录态获取）
    @ApiModelProperty(hidden = true)
    private Long userId;

    // 动态ID
    @NotNull(message = "动态ID不能为空")
    @ApiModelProperty(value = "动态ID", required = true, example = "1")
    private Long dynamicId;

    /**
     * 操作类型：
     * 0-点赞
     * 1-取消点赞
     * 2-收藏
     * 3-取消收藏
     */
    @NotNull(message = "操作类型不能为空")
    @ApiModelProperty(value = "操作类型：0-点赞，1-取消点赞，2-收藏，3-取消收藏", required = true, example = "0")
    private Integer operateType;

    /**
     * 判断是否为点赞操作
     */
    public boolean isLikeOperation() {
        return operateType.equals(InteractionConstants.OP_LIKE) ||
                operateType.equals(InteractionConstants.OP_UNLIKE);
    }

    /**
     * 判断是否为收藏操作
     */
    public boolean isCollectOperation() {
        return operateType.equals(InteractionConstants.OP_COLLECT) ||
                operateType.equals(InteractionConstants.OP_UNCOLLECT);
    }

    /**
     * 判断是否为增加操作（点赞/收藏）
     */
    public boolean isAddOperation() {
        return operateType.equals(InteractionConstants.OP_LIKE) ||
                operateType.equals(InteractionConstants.OP_COLLECT);
    }

    /**
     * 判断是否为取消操作（取消点赞/取消收藏）
     */
    public boolean isRemoveOperation() {
        return operateType.equals(InteractionConstants.OP_UNLIKE) ||
                operateType.equals(InteractionConstants.OP_UNCOLLECT);
    }

    /**
     * 获取操作成功消息
     */
    public String getSuccessMessage() {
        switch (operateType) {
            case 0: return InteractionConstants.MSG_LIKE_SUCCESS;
            case 1: return InteractionConstants.MSG_UNLIKE_SUCCESS;
            case 2: return InteractionConstants.MSG_COLLECT_SUCCESS;
            case 3: return InteractionConstants.MSG_UNCOLLECT_SUCCESS;
            default: return "操作成功";
        }
    }
}