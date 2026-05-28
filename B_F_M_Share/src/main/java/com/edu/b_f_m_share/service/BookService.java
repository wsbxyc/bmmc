package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.BookVO;

import java.util.List;
import java.util.Map;

/**
 * 图书服务接口
 */
public interface BookService {

    /**
     * 获取图书榜单
     */
    List<BookVO> getBookChart(Long userId, String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 获取图书榜单总数
     */
    Long getBookChartTotal(String chartType, PageQueryDTO pageQueryDTO);

    /**
     * 按分类查找图书
     */
    List<BookVO> getBooksByCategory(Long userId, String category, PageQueryDTO pageQueryDTO);

    /**
     * 按分类查找图书总数
     */
    Long getBooksCountByCategory(String category, PageQueryDTO pageQueryDTO);

    /**
     * 获取图书详情
     */
    BookVO getBookDetail(Long userId, Long bookId);


    /**
     * 更新用户图书状态
     */
    void updateUserBookStatus(Long userId, Long bookId, Integer status);

    /**
     * 获取用户图书状态
     */
    Integer getUserBookStatus(Long userId, Long bookId);

    /**
     * 获取用户状态图书列表
     */
    List<BookVO> getUserBookListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户状态图书数量
     */
    Long getUserBookCountByStatus(Long userId, Integer status);

    /**
     * 获取图书统计数据
     */
    Map<String, Object> getBookStats(Long bookId);

    /**
     * 更新图书评论数
     * @param bookId 图书ID
     * @param delta 变化量（+1或-1）
     */
    void updateBookCommentCount(Long bookId, int delta);

    /**
     * 更新图书平均评分
     * @param bookId 图书ID
     */
    void updateBookAverageScore(Long bookId);

    // ========== 管理员接口 ==========

    /**
     * 分页查询图书列表（管理员）
     */
    Map<String, Object> getBookListAdmin(PageQueryDTO pageQueryDTO);

    /**
     * 新增图书
     */
    void saveBook(BookVO bookVO);

    /**
     * 更新图书
     */
    void updateBook(BookVO bookVO);

    /**
     * 删除图书
     */
    void deleteBook(Long id);

    /**
     * 获取推荐图书
     */
    List<BookVO> getRecommendBooks(Long userId);
}