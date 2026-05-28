package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 电影简单视图对象（用于搜索结果列表）
 */
@Data
@ApiModel(value = "电影简略信息")
public class FilmSimpleVO {

    @ApiModelProperty(value = "电影ID")
    private Long id;

    @ApiModelProperty(value = "电影名称")
    private String filmName;

    @ApiModelProperty(value = "导演")
    private String director;

    @ApiModelProperty(value = "封面图片URL")
    private String coverUrl;

    @ApiModelProperty(value = "平均评分")
    private Double averageScore;

    @ApiModelProperty(value = "分类")
    private String category;

    @ApiModelProperty(value = "上映状态（0-已下架，1-正在上映，2-即将上映）")
    private Integer releaseStatus;

    @ApiModelProperty(value = "用户状态（1-想看，2-在看，3-看过，0-未标记）")
    private Integer userStatus;

    @ApiModelProperty(value = "用户状态描述")
    private String userStatusDesc;
}