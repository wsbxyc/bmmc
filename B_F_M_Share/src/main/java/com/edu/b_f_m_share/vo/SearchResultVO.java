package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 统一搜索结果VO（类似豆瓣的搜索结果页）
 */
@Data
@ApiModel(value = "统一搜索结果VO", description = "搜索返回的综合结果")
public class SearchResultVO {

    @ApiModelProperty(value = "搜索关键词", example = "周杰伦")
    private String keyword;

    @ApiModelProperty(value = "动态列表")
    private List<MomentSimpleVO> moments;

    @ApiModelProperty(value = "动态总数")
    private Long momentTotal;

    @ApiModelProperty(value = "用户列表")
    private List<UserSimpleVO> users;

    @ApiModelProperty(value = "用户总数")
    private Long userTotal;

    @ApiModelProperty(value = "图书列表")
    private List<BookSimpleVO> books;

    @ApiModelProperty(value = "图书总数")
    private Long bookTotal;

    @ApiModelProperty(value = "电影列表")
    private List<FilmSimpleVO> movies;

    @ApiModelProperty(value = "电影总数")
    private Long movieTotal;

    @ApiModelProperty(value = "音乐列表")
    private List<MusicSimpleVO> musics;

    @ApiModelProperty(value = "音乐总数")
    private Long musicTotal;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer pageNum;

    @ApiModelProperty(value = "每页条数", example = "10")
    private Integer pageSize;

    @ApiModelProperty(value = "是否有更多", example = "true")
    private Boolean hasMore;
}