package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.FilmConstants;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.FilmActionDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.FilmService;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.util.JsonUtil;  // 需要创建这个工具类
import com.edu.b_f_m_share.vo.FilmVO;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;  // 改为StringRedisTemplate
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 电影模块控制器
 * 对应需求：011（电影模块）
 */
@Slf4j
@RestController
@RequestMapping("/film")
@Api(tags = "电影模块接口")
public class FilmController {

    @Autowired
    private FilmService filmService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;  // 改为StringRedisTemplate

    @Autowired
    private JsonUtil jsonUtil;  // 注入Json工具类

    /**
     * 获取电影榜单列表（带Redis缓存）
     * 对应需求：011（高分电影榜、正在上映、即将上映）
     */
    @GetMapping("/chart/{chartType}")
    @ApiOperation("获取电影榜单")
    public ResultVO<Map<String, Object>> getFilmChart(
            @ApiParam(value = "榜单类型：high-高分电影，showing-正在上映，coming-即将上映", required = true)
            @PathVariable String chartType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info(FilmConstants.LOG_GET_CHART, userId, chartType,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        String cacheKey = RedisConstant.FILM_CHART_PREFIX + chartType + ":"
                + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();
        String totalCacheKey = cacheKey + ":total";

        List<FilmVO> list;
        Long total;

        // 从缓存获取榜单数据
        String listJson = stringRedisTemplate.opsForValue().get(cacheKey);
        String totalStr = stringRedisTemplate.opsForValue().get(totalCacheKey);

        if (listJson != null && totalStr != null) {
            try {
                list = jsonUtil.fromJsonList(listJson, FilmVO.class);
                total = Long.parseLong(totalStr);
                log.info("从缓存获取榜单数据，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("榜单数据反序列化失败，key: {}", cacheKey, e);
                list = null;
                total = null;
                // 删除错误的缓存
                stringRedisTemplate.delete(cacheKey);
                stringRedisTemplate.delete(totalCacheKey);
            }
        } else {
            list = null;
            total = null;
        }

        if (list == null || total == null) {
            log.info("缓存未命中，从数据库查询榜单数据");
            list = filmService.getFilmChart(userId, chartType, pageQueryDTO);
            total = filmService.getFilmChartTotal(chartType, pageQueryDTO);

            // 存入缓存
            String listJsonStr = jsonUtil.toJson(list);
            stringRedisTemplate.opsForValue().set(cacheKey, listJsonStr, 10, TimeUnit.MINUTES);
            stringRedisTemplate.opsForValue().set(totalCacheKey, String.valueOf(total), 10, TimeUnit.MINUTES);
        }

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));
        pageResult.put("chartType", chartType);
        pageResult.put("chartName", getChartName(chartType));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取电影详情（带Redis缓存）
     */
    @GetMapping("/detail/{filmId}")
    @ApiOperation("获取电影详情")
    public ResultVO<FilmVO> getFilmDetail(
            @PathVariable Long filmId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FilmConstants.LOG_GET_DETAIL, userId, filmId);

        String cacheKey = RedisConstant.FILM_DETAIL_PREFIX + filmId;

        // 从缓存获取
        String jsonStr = stringRedisTemplate.opsForValue().get(cacheKey);
        FilmVO filmVO = null;

        if (jsonStr != null) {
            try {
                filmVO = jsonUtil.fromJson(jsonStr, FilmVO.class);
                log.info("从缓存获取电影详情，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("电影详情反序列化失败，key: {}", cacheKey, e);
                stringRedisTemplate.delete(cacheKey);
            }
        }

        if (filmVO == null) {
            log.info("电影详情缓存未命中，从数据库查询");
            filmVO = filmService.getFilmDetail(userId, filmId);

            if (filmVO != null) {
                String jsonStrToSave = jsonUtil.toJson(filmVO);
                stringRedisTemplate.opsForValue().set(cacheKey, jsonStrToSave, 30, TimeUnit.MINUTES);
            }
        }

        return ResultVO.success(filmVO);
    }

    /**
     * 按分类查找电影
     */
    @GetMapping("/category/{category}")
    @ApiOperation("按分类查找电影")
    public ResultVO<Map<String, Object>> getFilmsByCategory(
            @ApiParam(value = "分类名称", required = true)
            @PathVariable String category,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info("按分类查找电影，用户ID：{}，分类：{}", userId, category);

        List<FilmVO> list = filmService.getFilmsByCategory(userId, category, pageQueryDTO);
        Long total = filmService.getFilmsCountByCategory(category, pageQueryDTO);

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
     * 获取电影评论列表（带缓存）
     */
    @GetMapping("/comments/{filmId}")
    @ApiOperation("获取电影评论列表")
    public ResultVO<Map<String, Object>> getFilmComments(
            @PathVariable Long filmId,
            @ApiParam(value = "排序方式（0-最新，1-最热）")
            @RequestParam(defaultValue = "0") Integer sortType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.setSortType(sortType);
        pageQueryDTO.checkSortType();

        log.info(FilmConstants.LOG_GET_COMMENTS, userId, filmId,
                sortType == 0 ? "最新" : "最热");

        String cacheKey = RedisConstant.FILM_COMMENT_PREFIX + filmId + ":"
                + sortType + ":" + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();
        String totalCacheKey = cacheKey + ":total";

        List<CommentVO> list;
        Long total;

        // 从缓存获取
        String listJson = stringRedisTemplate.opsForValue().get(cacheKey);
        String totalStr = stringRedisTemplate.opsForValue().get(totalCacheKey);

        if (listJson != null && totalStr != null) {
            try {
                list = jsonUtil.fromJsonList(listJson, CommentVO.class);
                total = Long.parseLong(totalStr);
                log.info("从缓存获取评论列表，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("评论列表反序列化失败", e);
                list = null;
                total = null;
                stringRedisTemplate.delete(cacheKey);
                stringRedisTemplate.delete(totalCacheKey);
            }
        } else {
            list = null;
            total = null;
        }

        if (list == null || total == null) {
            list = commentService.getCommentList(userId, FilmConstants.TARGET_TYPE_FILM, filmId, pageQueryDTO);
            total = commentService.getCommentTotal(FilmConstants.TARGET_TYPE_FILM, filmId, pageQueryDTO);

            String listJsonStr = jsonUtil.toJson(list);
            stringRedisTemplate.opsForValue().set(cacheKey, listJsonStr, 5, TimeUnit.MINUTES);
            stringRedisTemplate.opsForValue().set(totalCacheKey, String.valueOf(total), 5, TimeUnit.MINUTES);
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
     * 电影统一操作接口
     */
    @PostMapping("/action")
    @ApiOperation("电影统一操作（状态修改+评分+评论+同步到动态）")
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<Map<String, Object>> filmAction(
            @Valid @RequestBody FilmActionDTO actionDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        actionDTO.setUserId(userId);

        log.info("用户{}对电影{}执行操作 - 状态: {}, 评分: {}, 同步: {}",
                userId, actionDTO.getFilmId(), actionDTO.getStatus(),
                actionDTO.getRating(), actionDTO.getSyncToMoment());

        Map<String, Object> result = new HashMap<>();

        // 1. 更新用户电影状态（如果有）
        if (actionDTO.getStatus() != null) {
            filmService.updateUserFilmStatus(
                    userId,
                    actionDTO.getFilmId(),
                    actionDTO.getStatus()
            );
            result.put("status", actionDTO.getStatus());
            result.put("statusDesc", getStatusDesc(actionDTO.getStatus()));
            log.info("更新电影状态成功: {} -> {}", actionDTO.getFilmId(), actionDTO.getStatus());
        }

        // 2. 发布评价（如果有评分或评论）
        CommentVO commentVO = null;
        if (actionDTO.getRating() != null ||
                (actionDTO.getContent() != null && !actionDTO.getContent().isEmpty())) {

            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setTargetType(FilmConstants.TARGET_TYPE_FILM);
            commentDTO.setTargetId(actionDTO.getFilmId());
            commentDTO.setCommentContent(actionDTO.getContent());
            commentDTO.setRating(actionDTO.getRating());
            commentDTO.setSyncToMoment(actionDTO.getSyncToMoment());
            commentDTO.setMomentVisibility(actionDTO.getMomentVisibility());
            commentDTO.setUserId(userId);

            commentVO = commentService.publishComment(commentDTO);
            filmService.updateFilmAverageScore(actionDTO.getFilmId());
            result.put("comment", commentVO);
            log.info("发布评价成功，评论ID: {}", commentVO.getCommentId());
        }

        // 3. 清除相关缓存
        clearFilmCache(actionDTO.getFilmId());

        // 4. 获取更新后的电影统计数据
        Map<String, Object> stats = filmService.getFilmStats(actionDTO.getFilmId());
        result.put("stats", stats);

        // 5. 如果需要同步到动态，清除用户动态缓存
        if (actionDTO.getSyncToMoment() != null && actionDTO.getSyncToMoment()) {
            String userMomentCacheKey = RedisConstant.MOMENT_USER_PREFIX + userId;
            stringRedisTemplate.delete(userMomentCacheKey);
            log.info("清除用户{}的动态缓存", userId);
        }

        result.put("filmId", actionDTO.getFilmId());
        result.put("userId", userId);
        result.put("timestamp", System.currentTimeMillis());

        return ResultVO.success(result, "操作成功");
    }

    /**
     * 获取猜你喜欢推荐列表
     */
    @GetMapping("/recommend")
    @ApiOperation("获取猜你喜欢推荐列表")
    public ResultVO<List<FilmVO>> getRecommendFilms(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取电影推荐列表，userId: {}", userId);
        return ResultVO.success(filmService.getRecommendFilms(userId));
    }

    /**
     * 获取用户对电影的状态
     */
    @GetMapping("/status/{filmId}")
    @ApiOperation("获取用户电影状态")
    public ResultVO<Map<String, Object>> getUserFilmStatus(
            @PathVariable Long filmId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FilmConstants.LOG_GET_STATUS, userId, filmId);

        Integer status = filmService.getUserFilmStatus(userId, filmId);

        Map<String, Object> result = new HashMap<>();
        result.put("filmId", filmId);
        result.put("status", status);
        result.put("statusDesc", getStatusDesc(status));

        return ResultVO.success(result);
    }

    /**
     * 获取用户状态电影列表
     */
    @GetMapping("/status/list/{status}")
    @ApiOperation("获取用户状态电影列表")
    public ResultVO<Map<String, Object>> getUserFilmListByStatus(
            @ApiParam(value = "状态：1-想看，2-在看，3-看过，0-全部")
            @PathVariable Integer status,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("获取用户状态电影列表，userId: {}, status: {}", userId, status);

        List<FilmVO> list = filmService.getUserFilmListByStatus(userId, status, pageQueryDTO);
        Long total = filmService.getUserFilmCountByStatus(userId, status);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result);
    }

    /**
     * 获取电影统计数据
     */
    @GetMapping("/stats/{filmId}")
    @ApiOperation("获取电影统计数据")
    public ResultVO<Map<String, Object>> getFilmStats(
            @PathVariable Long filmId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(FilmConstants.LOG_GET_STATS, userId, filmId);

        Map<String, Object> stats = filmService.getFilmStats(filmId);
        return ResultVO.success(stats);
    }

    /**
     * 获取榜单名称
     */
    private String getChartName(String chartType) {
        switch (chartType) {
            case FilmConstants.CHART_TYPE_HIGH_SCORE:
                return FilmConstants.CHART_NAME_HIGH_SCORE;
            case FilmConstants.CHART_TYPE_SHOWING:
                return FilmConstants.CHART_NAME_SHOWING;
            case FilmConstants.CHART_TYPE_COMING:
                return FilmConstants.CHART_NAME_COMING;
            default:
                return "电影榜单";
        }
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return FilmConstants.STATUS_DESC_NONE;
        switch (status) {
            case 1: return FilmConstants.STATUS_DESC_WANT;
            case 2: return FilmConstants.STATUS_DESC_WATCHING;
            case 3: return FilmConstants.STATUS_DESC_WATCHED;
            default: return FilmConstants.STATUS_DESC_NONE;
        }
    }

    /**
     * 清除电影相关所有缓存
     */
    private void clearFilmCache(Long filmId) {
        // 清除详情缓存
        String detailCacheKey = RedisConstant.FILM_DETAIL_PREFIX + filmId;
        stringRedisTemplate.delete(detailCacheKey);
        log.info("清除电影详情缓存，key：{}", detailCacheKey);

        // 清除评论缓存
        String commentCachePattern = RedisConstant.FILM_COMMENT_PREFIX + filmId + ":*";
        java.util.Set<String> keys = stringRedisTemplate.keys(commentCachePattern);
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
            log.info("清除电影评论缓存，keys：{}", keys);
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
