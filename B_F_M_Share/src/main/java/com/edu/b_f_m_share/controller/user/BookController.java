package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.BookConstants;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.BookActionDTO;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.BookService;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.BookVO;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.vo.ResultVO;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 图书模块控制器
 * 对应需求：010（图书模块）
 */
@Slf4j
@RestController
@RequestMapping("/book")
@Api(tags = "图书模块接口")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private CommentService commentService;

    // 改为注入 StringRedisTemplate
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;  // 注入ObjectMapper用于序列化



    /**
     * 获取图书详情
     */
    @GetMapping("/detail/{bookId}")
    @ApiOperation("获取图书详情")
    public ResultVO<BookVO> getBookDetail(@PathVariable Long bookId, HttpServletRequest request) {
        //获取当前登录用户ID
        Long userId = getCurrentUserId(request);
        log.info(BookConstants.LOG_GET_DETAIL, userId, bookId);

        String cacheKey = RedisConstant.BOOK_DETAIL_PREFIX + bookId;

        // 从Redis获取
        String jsonStr = stringRedisTemplate.opsForValue().get(cacheKey);
        BookVO bookVO = null;

        if (jsonStr != null) {
            // 缓存命中，需要将JSON字符串反序列化为Java对象
            try {
                bookVO = objectMapper.readValue(jsonStr, BookVO.class);
                log.info("从缓存获取图书详情，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("JSON反序列化失败，key: {}", cacheKey, e);
                // 反序列化失败，删除错误的缓存
                stringRedisTemplate.delete(cacheKey);
            }
        }

        if (bookVO == null) {
            log.info("图书详情缓存未命中，从数据库查询");
            bookVO = bookService.getBookDetail(userId, bookId);

            if (bookVO != null) {
                try {
                    String json = objectMapper.writeValueAsString(bookVO);
                    stringRedisTemplate.opsForValue().set(cacheKey, json, 30, TimeUnit.MINUTES);
                } catch (Exception e) {
                    log.error("JSON序列化失败", e);
                }
            }
        }

        return ResultVO.success(bookVO);
    }

    /**
     * 获取图书榜单列表
     */
    @GetMapping("/chart/{chartType}")
    @ApiOperation("获取图书榜单")
    public ResultVO<Map<String, Object>> getBookChart(
            @ApiParam(value = "榜单类型：high-高分图书榜，recommend-推荐书籍榜", required = true)
            @PathVariable String chartType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info(BookConstants.LOG_GET_CHART, userId, chartType,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        String cacheKey = RedisConstant.BOOK_CHART_PREFIX + chartType + ":"
                + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();
        String totalCacheKey = cacheKey + ":total";

        List<BookVO> list;
        Long total;

        // 尝试从缓存获取
        String listJson = stringRedisTemplate.opsForValue().get(cacheKey);
        String totalStr = stringRedisTemplate.opsForValue().get(totalCacheKey);

        if (listJson != null && totalStr != null) {
            try {
                // 反序列化List<BookVO>
                JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, BookVO.class);
                list = objectMapper.readValue(listJson, type);
                total = Long.parseLong(totalStr);
                log.info("从缓存获取榜单数据，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("榜单数据反序列化失败", e);
                list = null;
                total = null;
            }
        } else {
            list = null;
            total = null;
        }

        if (list == null || total == null) {
            log.info("缓存未命中，从数据库查询榜单数据");
            list = bookService.getBookChart(userId, chartType, pageQueryDTO);
            total = bookService.getBookChartTotal(chartType, pageQueryDTO);

            try {
                // 存入缓存
                String listJsonStr = objectMapper.writeValueAsString(list);
                stringRedisTemplate.opsForValue().set(cacheKey, listJsonStr, 10, TimeUnit.MINUTES);
                stringRedisTemplate.opsForValue().set(totalCacheKey, String.valueOf(total), 10, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.error("榜单数据序列化失败", e);
            }
        }

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        // ... 其他代码
        return ResultVO.success(pageResult);
    }

    /**
     * 按分类查找图书
     */
    @GetMapping("/category/{category}")
    @ApiOperation("按分类查找图书")
    public ResultVO<Map<String, Object>> getBooksByCategory(
            @ApiParam(value = "分类名称", required = true)
            @PathVariable String category,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("按分类查找图书，用户ID：{}，分类：{}", userId, category);

        List<BookVO> list = bookService.getBooksByCategory(userId, category, pageQueryDTO);
        Long total = bookService.getBooksCountByCategory(category, pageQueryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));
        pageResult.put("category", category);

        return ResultVO.success(pageResult);
    }

    /**
     * 获取图书评论列表（带缓存）
     */
    @GetMapping("/comments/{bookId}")
    @ApiOperation("获取图书评论列表")
    public ResultVO<Map<String, Object>> getBookComments(
            @PathVariable Long bookId,
            @ApiParam(value = "排序方式（0-最新，1-最热）")
            @RequestParam(defaultValue = "0") Integer sortType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.setSortType(sortType);
        pageQueryDTO.checkSortType();

        log.info(BookConstants.LOG_GET_COMMENTS, userId, bookId,
                sortType == 0 ? "最新" : "最热");

        String cacheKey = RedisConstant.BOOK_COMMENT_PREFIX + bookId + ":"
                + sortType + ":" + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();

        List<CommentVO> list;
        Long total;

        @SuppressWarnings("unchecked")
        List<CommentVO> cachedList = (List<CommentVO>) redisTemplate.opsForValue().get(cacheKey);
        String totalCacheKey = cacheKey + ":total";
        
        // Fix: Use Long.valueOf or handle potential integer type from Redis
        Object cachedTotalObj = redisTemplate.opsForValue().get(totalCacheKey);
        Long cachedTotal = null;
        if (cachedTotalObj != null) {
            if (cachedTotalObj instanceof Integer) {
                cachedTotal = ((Integer) cachedTotalObj).longValue();
            } else if (cachedTotalObj instanceof Long) {
                cachedTotal = (Long) cachedTotalObj;
            } else {
                try {
                    cachedTotal = Long.valueOf(cachedTotalObj.toString());
                } catch (NumberFormatException e) {
                    log.error("Failed to parse cached total: {}", cachedTotalObj, e);
                }
            }
        }

        if (cachedList != null && cachedTotal != null) {
            log.info("从缓存获取评论列表，缓存key：{}", cacheKey);
            list = cachedList;
            total = cachedTotal;
        } else {
            list = commentService.getCommentList(userId, BookConstants.TARGET_TYPE_BOOK, bookId, pageQueryDTO);
            total = commentService.getCommentTotal(BookConstants.TARGET_TYPE_BOOK, bookId, pageQueryDTO);

            redisTemplate.opsForValue().set(cacheKey, list, 5, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set(totalCacheKey, total, 5, TimeUnit.MINUTES);
        }

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 图书统一操作接口
     * 一次请求完成：状态修改 + 评分 + 评论 + 同步到动态
     */
    @PostMapping("/action")
    @ApiOperation("图书统一操作（状态修改+评分+评论+同步到动态）")
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<Map<String, Object>> bookAction(
            @Valid @RequestBody BookActionDTO actionDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        actionDTO.setUserId(userId);

        log.info("用户{}对图书{}执行操作 - 状态: {}, 评分: {}, 同步: {}",
                userId, actionDTO.getBookId(), actionDTO.getStatus(),
                actionDTO.getRating(), actionDTO.getSyncToMoment());

        Map<String, Object> result = new HashMap<>();

        // 1. 更新用户图书状态（如果有）
        if (actionDTO.getStatus() != null) {
            bookService.updateUserBookStatus(
                    userId,
                    actionDTO.getBookId(),
                    actionDTO.getStatus()
            );
            result.put("status", actionDTO.getStatus());
            result.put("statusDesc", getStatusDesc(actionDTO.getStatus()));
            log.info("更新图书状态成功: {} -> {}", actionDTO.getBookId(), actionDTO.getStatus());
        }

        // 2. 发布评价（如果有评分或评论）
        CommentVO commentVO = null;
        if (actionDTO.getRating() != null ||
                (actionDTO.getContent() != null && !actionDTO.getContent().isEmpty())) {

            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setTargetType(BookConstants.TARGET_TYPE_BOOK);
            commentDTO.setTargetId(actionDTO.getBookId());
            commentDTO.setCommentContent(actionDTO.getContent());
            commentDTO.setRating(actionDTO.getRating());
            commentDTO.setSyncToMoment(actionDTO.getSyncToMoment());
            commentDTO.setMomentVisibility(actionDTO.getMomentVisibility());
            commentDTO.setUserId(userId);

            commentVO = commentService.publishComment(commentDTO);
            bookService.updateBookAverageScore(actionDTO.getBookId());
            result.put("comment", commentVO);
            log.info("发布评价成功，评论ID: {}", commentVO.getCommentId());
        }

        // 3. 清除相关缓存
        clearBookCache(actionDTO.getBookId());

        // 4. 获取更新后的图书统计数据
        Map<String, Object> stats = bookService.getBookStats(actionDTO.getBookId());

        // 处理null键
        Map<String, Object> safeStats = new HashMap<>();
        if (stats != null) {
            for (Map.Entry<String, Object> entry : stats.entrySet()) {
                String key = entry.getKey();
                if (key != null) {
                    safeStats.put(key, entry.getValue());
                }
            }
        }
        result.put("stats", safeStats);

        // 5. 如果需要同步到动态，清除用户动态缓存
        if (actionDTO.getSyncToMoment() != null && actionDTO.getSyncToMoment()) {
            String userMomentCacheKey = RedisConstant.MOMENT_USER_PREFIX + userId;
            redisTemplate.delete(userMomentCacheKey);
            log.info("清除用户{}的动态缓存", userId);
        }

        result.put("bookId", actionDTO.getBookId());
        result.put("userId", userId);
        result.put("timestamp", System.currentTimeMillis());

        return ResultVO.success(result, "操作成功");
    }

    /**
     * 获取猜你喜欢推荐列表
     */
    @GetMapping("/recommend")
    @ApiOperation("获取猜你喜欢推荐列表")
    public ResultVO<List<BookVO>> getRecommendBooks(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取图书推荐列表，userId: {}", userId);
        return ResultVO.success(bookService.getRecommendBooks(userId));
    }

    /**
     * 获取用户对图书的状态
     */
    @GetMapping("/status/{bookId}")
    @ApiOperation("获取用户图书状态")
    public ResultVO<Map<String, Object>> getUserBookStatus(
            @PathVariable Long bookId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(BookConstants.LOG_GET_STATUS, userId, bookId);

        Integer status = bookService.getUserBookStatus(userId, bookId);

        Map<String, Object> result = new HashMap<>();
        result.put("bookId", bookId);
        result.put("status", status);
        result.put("statusDesc", getStatusDesc(status));

        return ResultVO.success(result);
    }

    /**
     * 获取用户状态图书列表
     */
    @GetMapping("/status/list/{status}")
    @ApiOperation("获取用户状态图书列表")
    public ResultVO<Map<String, Object>> getUserBookListByStatus(
            @ApiParam(value = "状态：1-想读，2-在读，3-读过")
            @PathVariable Integer status,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(BookConstants.LOG_GET_USER_STATUS_LIST, userId, status);

        List<BookVO> list = bookService.getUserBookListByStatus(userId, status, pageQueryDTO);
        Long total = bookService.getUserBookCountByStatus(userId, status);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));
        pageResult.put("status", status);
        pageResult.put("statusDesc", getStatusDesc(status));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取图书统计数据
     */
    @GetMapping("/stats/{bookId}")
    @ApiOperation("获取图书统计数据")
    public ResultVO<Map<String, Object>> getBookStats(
            @PathVariable Long bookId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(BookConstants.LOG_GET_STATS, userId, bookId);

        Map<String, Object> stats = bookService.getBookStats(bookId);

        // 处理null键 - 创建新的Map，只包含非null的键
        Map<String, Object> safeStats = new HashMap<>();
        if (stats != null) {
            for (Map.Entry<String, Object> entry : stats.entrySet()) {
                String key = entry.getKey();
                if (key != null) {
                    safeStats.put(key, entry.getValue());
                } else {
                    log.warn("获取图书统计数据时发现null键，已忽略，对应的值：{}", entry.getValue());
                }
            }
        }

        return ResultVO.success(safeStats);
    }

    /**
     * 获取榜单名称
     */
    private String getChartName(String chartType) {
        switch (chartType) {
            case BookConstants.CHART_TYPE_HIGH_SCORE:
                return BookConstants.CHART_NAME_HIGH_SCORE;
            case BookConstants.CHART_TYPE_RECOMMEND:
                return BookConstants.CHART_NAME_RECOMMEND;
            default:
                return "图书榜单";
        }
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return BookConstants.STATUS_DESC_NONE;
        switch (status) {
            case 1: return BookConstants.STATUS_DESC_WANT;
            case 2: return BookConstants.STATUS_DESC_READING;
            case 3: return BookConstants.STATUS_DESC_READ;
            default: return BookConstants.STATUS_DESC_NONE;
        }
    }

    /**
     * 清除图书相关所有缓存
     */
    private void clearBookCache(Long bookId) {
        // 清除评论缓存
        String commentPattern = RedisConstant.BOOK_COMMENT_PREFIX + bookId + ":*";
        java.util.Set<String> commentKeys = redisTemplate.keys(commentPattern);
        if (commentKeys != null && !commentKeys.isEmpty()) {
            redisTemplate.delete(commentKeys);
            log.info("清除图书评论缓存，keys：{}", commentKeys);
        }

        // 清除详情缓存
        String detailCacheKey = RedisConstant.BOOK_DETAIL_PREFIX + bookId;
        stringRedisTemplate.delete(detailCacheKey); // Detail uses stringRedisTemplate in getBookDetail? Wait, let me check.
        // getBookDetail uses stringRedisTemplate for detail cache key.
        log.info("清除图书详情缓存，key：{}", detailCacheKey);

        // 清除榜单缓存（所有榜单类型）
        // 榜单缓存使用 stringRedisTemplate (json string)
        String[] chartTypes = {"high", "recommend"};
        for (String type : chartTypes) {
            String chartPattern = RedisConstant.BOOK_CHART_PREFIX + type + ":*";
            java.util.Set<String> chartKeys = stringRedisTemplate.keys(chartPattern);
            if (chartKeys != null && !chartKeys.isEmpty()) {
                stringRedisTemplate.delete(chartKeys);
                log.info("清除{}榜缓存，keys：{}", type, chartKeys);
            }
        }
    }

    /**
     * 从请求中获取当前用户ID（安全版本，token无效时返回null）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }
        token = token.substring(7);
        return JwtUtil.parseUserIdSafely(token);
    }
}
