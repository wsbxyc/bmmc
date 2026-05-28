package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 图书数据访问层接口
 */
@Mapper
public interface BookMapper {

    // ========== 基础CRUD ==========

    /**
     * 根据ID查询图书
     */
    Book getById(@Param("id") Long id);

    /**
     * 查询所有图书
     */
    List<Book> getAllBook();

    /**
     * 插入图书
     */
    void insert(Book book);

    /**
     * 更新图书信息
     */
    void update(Book book);

    /**
     * 逻辑删除图书
     */
    void delete(@Param("id") Long id);


    // ========== 榜单查询 ==========

    /**
     * 获取图书榜单列表
     */
    List<Book> getBookChart(@Param("chartType") String chartType,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    /**
     * 获取图书榜单总数
     */
    Long getBookChartTotal(@Param("chartType") String chartType);


    // ========== 分类查询 ==========

    /**
     * 按分类查找图书
     */
    List<Book> getBooksByCategory(@Param("category") String category,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    /**
     * 按分类查找图书总数
     */
    Long getBooksCountByCategory(@Param("category") String category);

    // ========== 用户图书状态 ==========

    /**
     * 查询用户对图书的状态
     */
    Integer getUserBookStatus(@Param("userId") Long userId,
                              @Param("bookId") Long bookId);

    /**
     * 插入用户图书关系
     */
    void insertUserBook(@Param("userId") Long userId,
                        @Param("bookId") Long bookId,
                        @Param("status") Integer status);

    /**
     * 更新用户图书关系
     */
    void updateUserBook(@Param("userId") Long userId,
                        @Param("bookId") Long bookId,
                        @Param("status") Integer status);

    /**
     * 删除用户图书关系
     */
    void deleteUserBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 获取用户特定状态的图书列表
     */
    List<Book> getUserBookListByStatus(@Param("userId") Long userId, 
                                      @Param("status") Integer status, 
                                      @Param("offset") int offset, 
                                      @Param("limit") int limit);

    /**
     * 获取用户特定状态的图书数量
     */
    Long getUserBookCountByStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 获取特定状态的用户数量
     */
    Integer getUserCountByStatus(@Param("bookId") Long bookId, @Param("status") Integer status);


    // ========== 评论与评分 ==========

    /**
     * 增加评论数
     */
    void incrementCommentCount(@Param("id") Long id);

    /**
     * 减少评论数
     */
    void decrementCommentCount(@Param("id") Long id);

    /**
     * 获取平均评分
     */
    Double getAverageRating(@Param("bookId") Long bookId);

    /**
     * 更新评分
     */
    void updateRating(@Param("id") Long id, @Param("rating") Double rating);

    /**
     * 获取评分分布
     */
    List<Map<String, Object>> getRatingDistribution(@Param("bookId") Long bookId);

    /**
     * 分页查询所有图书
     */
    List<Book> getBookList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取所有图书总数
     */
    Long getBookTotal();

    /**
     * 随机获取推荐图书（基于评分和时间的简单推荐）
     */
    List<Book> getRecommendBooks(@Param("limit") int limit);
}
