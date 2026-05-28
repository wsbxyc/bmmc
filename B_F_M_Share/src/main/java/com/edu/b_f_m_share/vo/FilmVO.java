package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 电影视图对象
 */
@Data
@ApiModel(value = "电影信息")
public class FilmVO {

    @ApiModelProperty(value = "电影ID")
    private Long id;

    @ApiModelProperty(value = "电影名称")
    private String filmName;

    @ApiModelProperty(value = "导演")
    private String director;

    @ApiModelProperty(value = "主演")
    private String actors;

    @ApiModelProperty(value = "上映日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date releaseDate;

    @ApiModelProperty(value = "封面图片URL")
    private String coverUrl;

    @ApiModelProperty(value = "简介")
    private String intro;

    @ApiModelProperty(value = "平均评分")
    private Double averageScore;

    @ApiModelProperty(value = "分类")
    private String category;

    @ApiModelProperty(value = "片长（分钟）")
    private Integer duration;

    @ApiModelProperty(value = "上映状态（0-已下架，1-正在上映，2-即将上映）")
    private Integer releaseStatus;

    @ApiModelProperty(value = "上映状态描述")
    private String releaseStatusDesc;

    @ApiModelProperty(value = "榜单类型")
    private Integer rankType;

    @ApiModelProperty(value = "评论数量")
    private Integer commentCount;

    @ApiModelProperty(value = "用户状态（1-想看，2-在看，3-看过，0-未标记）")
    private Integer userStatus;

    @ApiModelProperty(value = "想看人数")
    private Integer wantCount;

    @ApiModelProperty(value = "在看人数")
    private Integer watchingCount;

    @ApiModelProperty(value = "看过人数")
    private Integer watchedCount;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}