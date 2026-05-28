package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 图书视图对象
 */
@Data
@ApiModel(value = "图书信息")
public class BookVO {

    @ApiModelProperty(value = "图书ID")
    private Long id;

    @ApiModelProperty(value = "书名")
    private String bookName;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty(value = "出版社")
    private String publisher;

    @ApiModelProperty(value = "出版日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date publishDate;

    @ApiModelProperty(value = "ISBN号")
    private String isbn;

    @ApiModelProperty(value = "封面图片URL")
    private String coverUrl;

    @ApiModelProperty(value = "简介")
    private String intro;

    @ApiModelProperty(value = "平均评分")
    private Double averageScore;

    @ApiModelProperty(value = "分类")
    private String category;

    @ApiModelProperty(value = "页数")
    private Integer pageCount;

    @ApiModelProperty(value = "榜单类型")
    private Integer rankType;

    @ApiModelProperty(value = "评论数量")
    private Integer commentCount;

    @ApiModelProperty(value = "用户状态（1-想读，2-在读，3-读过，0-未标记）")
    private Integer userStatus;

    @ApiModelProperty(value = "想读人数")
    private Integer wantCount;

    @ApiModelProperty(value = "在读人数")
    private Integer readingCount;

    @ApiModelProperty(value = "读过人数")
    private Integer readCount;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}