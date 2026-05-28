package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 图书简单视图对象（用于搜索结果列表）
 */
@Data
@ApiModel(value = "图书简略信息")
public class BookSimpleVO {

    @ApiModelProperty(value = "图书ID")
    private Long id;

    @ApiModelProperty(value = "书名")
    private String bookName;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty(value = "封面图片URL")
    private String coverUrl;

    @ApiModelProperty(value = "平均评分")
    private Double averageScore;

    @ApiModelProperty(value = "分类")
    private String category;

    @ApiModelProperty(value = "用户状态（1-想读，2-在读，3-读过，0-未标记）")
    private Integer userStatus;

    @ApiModelProperty(value = "用户状态描述")
    private String userStatusDesc;
}