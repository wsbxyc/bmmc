package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 音乐VO（综合版）
 * 用于大多数场景，包含常用字段
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("音乐信息")
public class MusicVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty("音乐ID")
    private Long musicId;

    @ApiModelProperty("音乐名称")
    private String musicName;

    @ApiModelProperty("歌手")
    private String singer;

    @ApiModelProperty("专辑")
    private String album;

    @ApiModelProperty("封面URL")
    private String cover;

    @ApiModelProperty("封面URL（兼容字段）")
    private String coverUrl;

    @ApiModelProperty("音乐简介")
    private String intro;

    @ApiModelProperty("音乐简介（旧字段）")
    private String description;

    @ApiModelProperty("平均评分")
    private BigDecimal averageScore;

    @ApiModelProperty("分类")
    private String category;

    @ApiModelProperty("时长（秒）")
    private Integer duration;

    @ApiModelProperty("评论数")
    private Integer commentCount;

    @ApiModelProperty("榜单类型（1=热歌，2=飙升，3=新歌）")
    private Integer rankType;

    @ApiModelProperty("用户标记状态（1=想听，2=在听，3=听过，0=未标记）")
    private Integer userStatus;

    @ApiModelProperty("想听人数")
    private Integer wantCount;

    @ApiModelProperty("在听人数")
    private Integer listeningCount;

    @ApiModelProperty("听过人数")
    private Integer listenedCount;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}