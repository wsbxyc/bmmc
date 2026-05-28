package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 音乐简单视图对象（用于搜索结果列表）
 */
@Data
@ApiModel(value = "音乐简略信息")
public class MusicSimpleVO {

    @ApiModelProperty(value = "音乐ID")
    private Long id;

    @ApiModelProperty(value = "歌曲名称")
    private String musicName;

    @ApiModelProperty(value = "歌手")
    private String singer;

    @ApiModelProperty(value = "封面图片URL")
    private String coverUrl;

    @ApiModelProperty(value = "平均评分")
    private Double averageScore;

    @ApiModelProperty(value = "风格")
    private String genre;

    @ApiModelProperty(value = "用户状态（1-想听，2-在听，3-听过，0-未标记）")
    private Integer userStatus;

    @ApiModelProperty(value = "用户状态描述")
    private String userStatusDesc;
}