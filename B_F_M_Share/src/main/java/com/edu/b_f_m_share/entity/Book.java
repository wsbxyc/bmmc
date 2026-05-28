package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 图书实体类
 */
@Data
public class Book {
    /** 图书ID */
    private Long id;

    /** 书名 */
    private String bookName;

    /** 作者 */
    private String author;

    /** 出版社 */
    private String publisher;

    /** 出版日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date publishDate;

    /** ISBN号 */
    private String isbn;

    /** 封面图片URL */
    private String coverUrl;

    /** 简介 */
    private String intro;

    /** 平均评分 */
    private Double averageScore;

    /** 分类 */
    private String category;

    /** 页数 */
    private Integer pageCount;

    /** 榜单类型（1-高分图书，2-推荐书籍） */
    private Integer rankType;

    /** 评论数量 */
    private Integer commentCount;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 是否删除（0-未删除，1-已删除） */
    private Integer isDeleted;
}