package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.BookConstants;
import com.edu.b_f_m_share.dto.BookActionDTO;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.util.CFRecommendUtils;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Book;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.BookMapper;
import com.edu.b_f_m_share.service.BookService;
import com.edu.b_f_m_share.vo.BookVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;

/**
 * 图书服务实现类
 */
@Slf4j
@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String BOOK_CHART_CACHE_KEY = "book:chart:";
    private static final String BOOK_DETAIL_CACHE_KEY = "book:detail:";
    private static final String BOOK_STATS_CACHE_KEY = "book:stats:";
    private static final long CACHE_EXPIRE_MINUTES = 30; // 缓存过期时间

    @Override
    public List<BookVO> getBookChart(Long userId, String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String cacheKey = BOOK_CHART_CACHE_KEY + chartType + ":" + offset + ":" + pageQueryDTO.getPageSize();
        
        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                List<Book> cachedBookList = JSON.parseObject((String) cachedData, new TypeReference<List<Book>>(){});
                return cachedBookList.stream()
                        .map(book -> convertToVO(book, userId))
                        .collect(Collectors.toList());
            } else if (cachedData instanceof List) {
                 return ((List<Book>) cachedData).stream()
                        .map(book -> convertToVO(book, userId))
                        .collect(Collectors.toList());
            }
        }

        // 2. 缓存未命中，查数据库
        List<Book> bookList = bookMapper.getBookChart(chartType, offset, pageQueryDTO.getPageSize());

        // 3. 存入缓存
        if (!bookList.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(bookList), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return bookList.stream()
                .map(book -> convertToVO(book, userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<BookVO> getRecommendBooks(Long userId) {
        int limit = 10;
        List<Book> recommendBooks = new ArrayList<>();
        
        // 1. 获取所有图书评分数据 (targetType = 1)
        List<Comment> allComments = commentMapper.getAllRatingsByTargetType(1);
        
        // 2. 基于用户的协同过滤推荐
        List<Long> recommendIds = CFRecommendUtils.userBasedCollaborativeFiltering(userId, allComments, limit);
        
        // 3. 根据推荐ID获取图书信息
        if (recommendIds != null && !recommendIds.isEmpty()) {
            for (Long id : recommendIds) {
                Book book = bookMapper.getById(id);
                if (book != null) {
                    recommendBooks.add(book);
                }
            }
        }
        
        // 4. 如果推荐数量不足，使用随机推荐补齐
        if (recommendBooks.size() < limit) {
            int remain = limit - recommendBooks.size();
            List<Book> randomBooks = bookMapper.getRecommendBooks(limit); // 多取一点防止重复
            for (Book book : randomBooks) {
                if (recommendBooks.size() >= limit) break;
                // 防止重复添加
                boolean exists = recommendBooks.stream().anyMatch(b -> b.getId().equals(book.getId()));
                if (!exists) {
                    recommendBooks.add(book);
                }
            }
        }
        
        return recommendBooks.stream()
                .map(book -> convertToVO(book, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getBookChartTotal(String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }
        return bookMapper.getBookChartTotal(chartType);
    }

    @Override
    public List<BookVO> getBooksByCategory(Long userId, String category, PageQueryDTO pageQueryDTO) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Book> bookList = bookMapper.getBooksByCategory(category, offset, pageQueryDTO.getPageSize());

        return bookList.stream()
                .map(book -> convertToVO(book, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getBooksCountByCategory(String category, PageQueryDTO pageQueryDTO) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }
        return bookMapper.getBooksCountByCategory(category);
    }

    @Override
    public BookVO getBookDetail(Long userId, Long bookId) {
        if (bookId == null) {
            throw BusinessException.paramError("图书ID不能为空");
        }

        String cacheKey = BOOK_DETAIL_CACHE_KEY + bookId;
        Book book = null;

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                book = JSON.parseObject((String) cachedData, Book.class);
            } else if (cachedData instanceof Book) {
                book = (Book) cachedData;
            } else {
                 book = JSON.parseObject(JSON.toJSONString(cachedData), Book.class);
            }
        } else {
            // 2. 缓存未命中，查数据库
            book = bookMapper.getById(bookId);
            if (book == null) {
                throw BusinessException.resourceNotFound("图书不存在");
            }
            // 3. 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(book), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return convertToVO(book, userId);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserBookStatus(Long userId, Long bookId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (bookId == null) {
            throw BusinessException.paramError("图书ID不能为空");
        }

        Book book = bookMapper.getById(bookId);
        if (book == null) {
            throw BusinessException.resourceNotFound("图书不存在");
        }

        if (status != null && status != BookConstants.STATUS_NONE) {
            if (status < BookConstants.STATUS_WANT_TO_READ || status > BookConstants.STATUS_READ) {
                throw BusinessException.paramError("无效的状态值，状态必须为1-想读，2-在读，3-读过，0-取消标记");
            }
        }

        Integer currentStatus = bookMapper.getUserBookStatus(userId, bookId);

        try {
            if (status == null || status == BookConstants.STATUS_NONE) {
                if (currentStatus != null && currentStatus != BookConstants.STATUS_NONE) {
                    bookMapper.deleteUserBook(userId, bookId);
                    log.info(BookConstants.LOG_UPDATE_STATUS, userId, bookId, "取消标记");
                }
            } else {
                if (currentStatus == null || currentStatus == BookConstants.STATUS_NONE) {
                    bookMapper.insertUserBook(userId, bookId, status);
                    log.info(BookConstants.LOG_UPDATE_STATUS, userId, bookId, "新增状态：" + getStatusDesc(status));
                } else {
                    bookMapper.updateUserBook(userId, bookId, status);
                    log.info(BookConstants.LOG_UPDATE_STATUS, userId, bookId,
                            "更新状态：" + getStatusDesc(currentStatus) + " -> " + getStatusDesc(status));
                }
            }
        } catch (Exception e) {
            log.error("更新用户图书状态失败，userId：{}，bookId：{}，status：{}", userId, bookId, status, e);
            throw BusinessException.operateFailed("更新图书状态失败");
        }
    }

    @Override
    public Integer getUserBookStatus(Long userId, Long bookId) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (bookId == null) {
            throw BusinessException.paramError("图书ID不能为空");
        }

        Integer status = bookMapper.getUserBookStatus(userId, bookId);
        return status != null ? status : BookConstants.STATUS_NONE;
    }

    @Override
    public List<BookVO> getUserBookListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < BookConstants.STATUS_WANT_TO_READ || status > BookConstants.STATUS_READ)) {
            throw BusinessException.paramError("无效的状态值");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Book> bookList = bookMapper.getUserBookListByStatus(
                userId, status, offset, pageQueryDTO.getPageSize());

        return bookList.stream()
                .map(book -> convertToVO(book, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getUserBookCountByStatus(Long userId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < BookConstants.STATUS_WANT_TO_READ || status > BookConstants.STATUS_READ)) {
            throw BusinessException.paramError("无效的状态值");
        }

        return bookMapper.getUserBookCountByStatus(userId, status);
    }

    @Override
    public Map<String, Object> getBookStats(Long bookId) {
        if (bookId == null) {
            throw BusinessException.paramError("图书ID不能为空");
        }

        String cacheKey = BOOK_STATS_CACHE_KEY + bookId;
        
        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                return JSON.parseObject((String) cachedData, new TypeReference<Map<String, Object>>(){});
            } else if (cachedData instanceof Map) {
                return (Map<String, Object>) cachedData;
            } else {
                 return JSON.parseObject(JSON.toJSONString(cachedData), new TypeReference<Map<String, Object>>(){});
            }
        }

        // 先检查图书是否存在
        Book book = bookMapper.getById(bookId);
        if (book == null) {
            throw BusinessException.resourceNotFound("图书不存在");
        }

        try {
            // 构建返回的统计信息Map
            Map<String, Object> stats = new HashMap<>();

            // 1. 获取图书基本信息
            stats.put("id", book.getId());
            stats.put("bookName", book.getBookName());
            stats.put("author", book.getAuthor());
            stats.put("publisher", book.getPublisher());
            stats.put("publishDate", book.getPublishDate());
            stats.put("isbn", book.getIsbn());
            stats.put("coverUrl", book.getCoverUrl());
            stats.put("intro", book.getIntro());
            stats.put("category", book.getCategory());
            stats.put("pageCount", book.getPageCount());
            stats.put("rankType", book.getRankType());

            // 2. 获取统计信息 - 优先从book表的冗余字段获取
            stats.put("averageScore", book.getAverageScore() != null ? book.getAverageScore() : 0);
            stats.put("commentCount", book.getCommentCount() != null ? book.getCommentCount() : 0);

            // 3. 获取实时评论数和平均评分（从评论表）
            try {
                // Integer realtimeCommentCount = bookMapper.getCommentCount(bookId);
                // stats.put("realtimeCommentCount", realtimeCommentCount != null ? realtimeCommentCount : 0);
                // 直接使用 commentCount 字段
                stats.put("realtimeCommentCount", book.getCommentCount() != null ? book.getCommentCount() : 0);

                // Double realtimeAvgRating = bookMapper.getAverageRating(bookId);
                // stats.put("realtimeAvgRating", realtimeAvgRating != null ? realtimeAvgRating : 0);
                // 直接使用 averageScore 字段
                stats.put("realtimeAvgRating", book.getAverageScore() != null ? book.getAverageScore() : 0);

                // 获取评分分布
                List<Map<String, Object>> ratingDistribution = bookMapper.getRatingDistribution(bookId);
                stats.put("ratingDistribution", ratingDistribution != null ? ratingDistribution : new ArrayList<>());
            } catch (Exception e) {
                log.warn("获取图书实时评论统计失败，bookId：{}", bookId, e);
                stats.put("realtimeCommentCount", 0);
                stats.put("realtimeAvgRating", 0);
                stats.put("ratingDistribution", new ArrayList<>());
            }

            // 4. 获取用户状态统计
            try {
                Integer wantCount = bookMapper.getUserCountByStatus(bookId, BookConstants.STATUS_WANT_TO_READ);
                Integer readingCount = bookMapper.getUserCountByStatus(bookId, BookConstants.STATUS_READING);
                Integer readCount = bookMapper.getUserCountByStatus(bookId, BookConstants.STATUS_READ);

                stats.put("wantCount", wantCount != null ? wantCount : 0);
                stats.put("readingCount", readingCount != null ? readingCount : 0);
                stats.put("readCount", readCount != null ? readCount : 0);
            } catch (Exception e) {
                log.warn("获取图书用户状态统计失败，bookId：{}", bookId, e);
                stats.put("wantCount", 0);
                stats.put("readingCount", 0);
                stats.put("readCount", 0);
            }

            // 5. 添加时间信息
            stats.put("createTime", book.getCreateTime());
            stats.put("updateTime", book.getUpdateTime());

            // 补充 ratingCount 字段，前端界面需要
            stats.put("ratingCount", book.getCommentCount() != null ? book.getCommentCount() : 0);
            // 补充 avgScore 字段，前端界面需要
            stats.put("avgScore", book.getAverageScore() != null ? book.getAverageScore() : 0);

            // 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(stats), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            return stats;

        } catch (Exception e) {
            log.error("获取图书统计数据失败，bookId：{}", bookId, e);
            throw BusinessException.systemError("获取图书统计数据失败");
        }
    }

    @Override
    public void updateBookCommentCount(Long bookId, int delta) {
        if (delta > 0) {
            bookMapper.incrementCommentCount(bookId);
        } else {
            bookMapper.decrementCommentCount(bookId);
        }
        clearBookCache(bookId);
    }

    @Override
    public void updateBookAverageScore(Long bookId) {
        Double avgRating = bookMapper.getAverageRating(bookId);
        if (avgRating != null) {
            // 直接存储平均值（10分制），保留一位小数
            double score = Math.round(avgRating * 10.0) / 10.0;
            bookMapper.updateRating(bookId, score);
            log.info("更新图书平均分: bookId={}, 平均值={}, 存储值={}", bookId, avgRating, score);
        } else {
            bookMapper.updateRating(bookId, 0.0);
        }
        clearBookCache(bookId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void publishBookComment(Long userId, BookActionDTO bookActionDTO) {
        // 1. 调用通用评论服务发布评论（允许只评分不写评论）
        boolean hasContent = bookActionDTO.getContent() != null && !bookActionDTO.getContent().trim().isEmpty();
        boolean hasRating = bookActionDTO.getRating() != null && bookActionDTO.getRating() > 0;
        
        if (hasContent || hasRating) {
            CommentDTO commentDTO = CommentDTO.builder()
                    .userId(userId)
                    .targetType(1) // 1-图书
                    .targetId(bookActionDTO.getBookId())
                    .commentContent(bookActionDTO.getContent())
                    .rating(bookActionDTO.getRating())
                    .syncToMoment(bookActionDTO.getSyncToMoment())
                    .momentVisibility(bookActionDTO.getMomentVisibility())
                    .build();

            // 发布评论（Service内部已处理违禁词检测）
            try {
                CommentVO commentVO = commentService.publishComment(commentDTO);

                // 2. 如果评论审核不通过，记录日志
                if (commentVO.getAuditStatus() != null && commentVO.getAuditStatus() == 0) {
                    log.info("评论包含违禁词需审核，暂不更新图书统计信息，用户ID：{}，图书ID：{}", 
                            userId, bookActionDTO.getBookId());
                }
            } catch (BusinessException e) {
                // 如果是违禁词异常，我们捕获它，不让整个事务回滚，因为我们还需要更新用户状态
                if (e.getCode() == 500 && e.getMessage().contains("违禁词")) {
                    log.warn("评论包含违禁词，发布失败，但继续更新用户状态");
                } else {
                    throw e;
                }
            }
        }

        // 3. 更新用户图书状态
        updateUserBookStatus(userId, bookActionDTO.getBookId(), bookActionDTO.getStatus());
    }

    // ========== 管理员接口 ==========

    @Override
    public Map<String, Object> getBookListAdmin(PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Book> bookList = bookMapper.getBookList(offset, pageQueryDTO.getPageSize());
        Long total = bookMapper.getBookTotal();

        List<BookVO> voList = bookList.stream()
                .map(book -> convertToVO(book, null))
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", voList);
        result.put("total", total);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBook(BookVO bookVO) {
        Book book = new Book();
        BeanUtils.copyProperties(bookVO, book);
        // 设置默认值
        if (book.getRankType() == null || book.getRankType() == 0) book.setRankType(3);
        if (book.getCommentCount() == null) book.setCommentCount(0);
        if (book.getAverageScore() == null) book.setAverageScore(0.0);
        bookMapper.insert(book);
        clearBookCache(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBook(BookVO bookVO) {
        if (bookVO.getId() == null) {
            throw BusinessException.paramError("ID不能为空");
        }
        Book book = new Book();
        BeanUtils.copyProperties(bookVO, book);
        bookMapper.update(book);
        clearBookCache(bookVO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBook(Long id) {
        bookMapper.delete(id);
        clearBookCache(id);
    }

    // ========== 私有方法 ==========

    private BookVO convertToVO(Book book, Long userId) {
        if (book == null) {
            return null;
        }

        BookVO bookVO = new BookVO();

        // 使用BeanUtils复制同名属性
        BeanUtils.copyProperties(book, bookVO);

        // 确保评论数量不为null
        if (bookVO.getCommentCount() == null) {
            bookVO.setCommentCount(0);
        }

        // 设置用户状态
        if (userId != null) {
            try {
                Integer userStatus = bookMapper.getUserBookStatus(userId, book.getId());
                bookVO.setUserStatus(userStatus != null ? userStatus : BookConstants.STATUS_NONE);
            } catch (Exception e) {
                log.warn("获取用户图书状态失败，userId：{}，bookId：{}", userId, book.getId());
                bookVO.setUserStatus(BookConstants.STATUS_NONE);
            }
        } else {
            bookVO.setUserStatus(BookConstants.STATUS_NONE);
        }

        // 设置各状态的人数统计
        try {
            bookVO.setWantCount(bookMapper.getUserCountByStatus(book.getId(), BookConstants.STATUS_WANT_TO_READ));
            bookVO.setReadingCount(bookMapper.getUserCountByStatus(book.getId(), BookConstants.STATUS_READING));
            bookVO.setReadCount(bookMapper.getUserCountByStatus(book.getId(), BookConstants.STATUS_READ));
        } catch (Exception e) {
            log.warn("获取图书状态统计失败，bookId：{}", book.getId());
            bookVO.setWantCount(0);
            bookVO.setReadingCount(0);
            bookVO.setReadCount(0);
        }

        return bookVO;
    }

    /**
     * 获取用户状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return BookConstants.STATUS_DESC_NONE;
        switch (status) {
            case 1:
                return BookConstants.STATUS_DESC_WANT;
            case 2:
                return BookConstants.STATUS_DESC_READING;
            case 3:
                return BookConstants.STATUS_DESC_READ;
            default:
                return BookConstants.STATUS_DESC_NONE;
        }
    }

    /**
     * 清除图书相关的缓存
     */
    private void clearBookCache(Long bookId) {
        try {
            if (bookId != null) {
                redisTemplate.delete(BOOK_DETAIL_CACHE_KEY + bookId);
                redisTemplate.delete(BOOK_STATS_CACHE_KEY + bookId);
            }
            java.util.Set<String> chartCacheKeys = redisTemplate.keys(BOOK_CHART_CACHE_KEY + "*");
            if (chartCacheKeys != null && !chartCacheKeys.isEmpty()) {
                redisTemplate.delete(chartCacheKeys);
            }
        } catch (Exception e) {
            log.warn("清除图书缓存失败，bookId：{}", bookId, e);
        }
    }
}
