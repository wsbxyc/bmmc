package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.MusicConstants;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.MusicActionDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.MusicService;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.util.JsonUtil;
import com.edu.b_f_m_share.vo.MusicVO;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
 * 音乐模块控制器
 * 对应需求：009（音乐模块）
 */
@Slf4j
@RestController
@RequestMapping("/music")
@Api(tags = "音乐模块接口")
public class MusicController {

    @Autowired
    private MusicService musicService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private JsonUtil jsonUtil;

    /**
     * 获取音乐榜单列表（带Redis缓存）
     */
    @GetMapping("/chart/{chartType}")
    @ApiOperation("获取音乐榜单")
    public ResultVO<Map<String, Object>> getMusicChart(
            @ApiParam(value = "榜单类型：hot-热歌榜，soar-飙升榜，new-新歌榜", required = true)
            @PathVariable String chartType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info(MusicConstants.LOG_GET_CHART, userId, chartType,
                pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        String cacheKey = RedisConstant.MUSIC_CHART_PREFIX + chartType + ":"
                + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();
        String totalCacheKey = cacheKey + ":total";

        List<MusicVO> list;
        Long total;

        // 从缓存获取榜单数据
        String listJson = stringRedisTemplate.opsForValue().get(cacheKey);
        String totalStr = stringRedisTemplate.opsForValue().get(totalCacheKey);

        if (listJson != null && totalStr != null) {
            try {
                list = jsonUtil.fromJsonList(listJson, MusicVO.class);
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
            list = musicService.getMusicChart(userId, chartType, pageQueryDTO);
            total = musicService.getMusicChartTotal(chartType, pageQueryDTO);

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
     * 获取音乐详情（带Redis缓存）
     */
    @GetMapping("/detail/{musicId}")
    @ApiOperation("获取音乐详情")
    public ResultVO<MusicVO> getMusicDetail(
            @PathVariable Long musicId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MusicConstants.LOG_GET_DETAIL, userId, musicId);

        String cacheKey = RedisConstant.MUSIC_DETAIL_PREFIX + musicId;

        // 从缓存获取
        String jsonStr = stringRedisTemplate.opsForValue().get(cacheKey);
        MusicVO musicVO = null;

        if (jsonStr != null) {
            try {
                musicVO = jsonUtil.fromJson(jsonStr, MusicVO.class);
                log.info("从缓存获取音乐详情，缓存key：{}", cacheKey);
            } catch (Exception e) {
                log.error("音乐详情反序列化失败，key: {}", cacheKey, e);
                stringRedisTemplate.delete(cacheKey);
            }
        }

        if (musicVO == null) {
            log.info("音乐详情缓存未命中，从数据库查询");
            musicVO = musicService.getMusicDetail(userId, musicId);

            if (musicVO != null) {
                String jsonStrToSave = jsonUtil.toJson(musicVO);
                stringRedisTemplate.opsForValue().set(cacheKey, jsonStrToSave, 30, TimeUnit.MINUTES);
            }
        }

        return ResultVO.success(musicVO);
    }

    /**
     * 根据分类获取音乐列表（带缓存）
     */
    @GetMapping("/category/{category}")
    @ApiOperation("根据分类获取音乐列表")
    public ResultVO<Map<String, Object>> getMusicByCategory(
            @PathVariable String category,
            @Valid PageQueryDTO pageQueryDTO) {

        log.info("根据分类查询音乐，category：{}，pageNum：{}，pageSize：{}",
                category, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        // 简单缓存 Key
        String cacheKey = "music:category:" + category + ":"
                + pageQueryDTO.getPageNum() + ":" + pageQueryDTO.getPageSize();
        String totalCacheKey = cacheKey + ":total";

        List<MusicVO> list;
        Long total;

        String listJson = stringRedisTemplate.opsForValue().get(cacheKey);
        String totalStr = stringRedisTemplate.opsForValue().get(totalCacheKey);

        if (listJson != null && totalStr != null) {
            try {
                list = jsonUtil.fromJsonList(listJson, MusicVO.class);
                total = Long.parseLong(totalStr);
            } catch (Exception e) {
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
            // Service 暂时不需要 userId，传 null 或者修改 Service
            // 这里为了简单，先假设 Service 不依赖 userId 进行个性化排序
            // 但如果 MusicVO 需要 isLiked 等状态，则需要 userId
            // 目前 MusicServiceImpl.getMusicByCategory 实现中 userId 传的是 null
            list = musicService.getMusicByCategory(category, pageQueryDTO);
            total = musicService.getMusicByCategoryTotal(category);

            if (list != null && !list.isEmpty()) {
                stringRedisTemplate.opsForValue().set(cacheKey, jsonUtil.toJson(list), 5, TimeUnit.MINUTES);
                stringRedisTemplate.opsForValue().set(totalCacheKey, String.valueOf(total), 5, TimeUnit.MINUTES);
            }
        }

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", pageQueryDTO.getPageNum());
        pageResult.put("pageSize", pageQueryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) (total != null ? total : 0) / pageQueryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 获取音乐评论列表（带缓存）
     */
    @GetMapping("/comments/{musicId}")
    @ApiOperation("获取音乐评论列表")
    public ResultVO<Map<String, Object>> getMusicComments(
            @PathVariable Long musicId,
            @ApiParam(value = "排序方式（0-最新，1-最热）")
            @RequestParam(defaultValue = "0") Integer sortType,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.setSortType(sortType);
        pageQueryDTO.checkSortType();

        log.info(MusicConstants.LOG_GET_COMMENTS, userId, musicId,
                sortType == 0 ? "最新" : "最热");

        String cacheKey = RedisConstant.MUSIC_COMMENT_PREFIX + musicId + ":"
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
            list = commentService.getCommentList(userId, MusicConstants.TARGET_TYPE_MUSIC, musicId, pageQueryDTO);
            total = commentService.getCommentTotal(MusicConstants.TARGET_TYPE_MUSIC, musicId, pageQueryDTO);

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
     * 音乐统一操作接口
     * 一次请求完成：状态修改 + 评分 + 评论 + 同步到动态
     */
    @PostMapping("/action")
    @ApiOperation("音乐统一操作（状态修改+评分+评论+同步到动态）")
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<Map<String, Object>> musicAction(
            @Valid @RequestBody MusicActionDTO actionDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        actionDTO.setUserId(userId);

        log.info("用户{}对音乐{}执行操作 - 状态: {}, 评分: {}, 同步: {}",
                userId, actionDTO.getMusicId(), actionDTO.getStatus(),
                actionDTO.getRating(), actionDTO.getSyncToMoment());

        Map<String, Object> result = new HashMap<>();

        // 1. 更新用户音乐状态（如果有）
        if (actionDTO.getStatus() != null) {
            musicService.updateUserMusicStatus(
                    userId,
                    actionDTO.getMusicId(),
                    actionDTO.getStatus()
            );
            result.put("status", actionDTO.getStatus());
            result.put("statusDesc", getStatusDesc(actionDTO.getStatus()));
            log.info("更新音乐状态成功: {} -> {}", actionDTO.getMusicId(), actionDTO.getStatus());
        }

        // 2. 发布评价（如果有评分或评论）
        CommentVO commentVO = null;
        if (actionDTO.getRating() != null ||
                (actionDTO.getContent() != null && !actionDTO.getContent().isEmpty())) {

            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setTargetType(MusicConstants.TARGET_TYPE_MUSIC);
            commentDTO.setTargetId(actionDTO.getMusicId());
            commentDTO.setCommentContent(actionDTO.getContent());
            commentDTO.setRating(actionDTO.getRating());
            commentDTO.setSyncToMoment(actionDTO.getSyncToMoment());
            commentDTO.setMomentVisibility(actionDTO.getMomentVisibility());
            commentDTO.setUserId(userId);

            commentVO = commentService.publishComment(commentDTO);
            musicService.updateMusicAverageScore(actionDTO.getMusicId());
            result.put("comment", commentVO);
            log.info("发布评价成功，评论ID: {}", commentVO.getCommentId());
        }

        // 3. 清除相关缓存
        clearMusicCache(actionDTO.getMusicId());

        // 4. 获取更新后的音乐统计数据
        Map<String, Object> stats = musicService.getMusicStats(actionDTO.getMusicId());
        result.put("stats", stats);

        // 5. 如果需要同步到动态，清除用户动态缓存
        if (actionDTO.getSyncToMoment() != null && actionDTO.getSyncToMoment()) {
            String userMomentCacheKey = RedisConstant.MOMENT_USER_PREFIX + userId;
            stringRedisTemplate.delete(userMomentCacheKey);
            log.info("清除用户{}的动态缓存", userId);
        }

        result.put("musicId", actionDTO.getMusicId());
        result.put("userId", userId);
        result.put("timestamp", System.currentTimeMillis());

        return ResultVO.success(result, "操作成功");
    }

    /**
     * 获取猜你喜欢推荐列表
     */
    @GetMapping("/recommend")
    @ApiOperation("获取猜你喜欢推荐列表")
    public ResultVO<List<MusicVO>> getRecommendMusics(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取音乐推荐列表，userId: {}", userId);
        return ResultVO.success(musicService.getRecommendMusics(userId));
    }

    /**
     * 获取用户对音乐的状态
     */
    @GetMapping("/status/{musicId}")
    @ApiOperation("获取用户音乐状态")
    public ResultVO<Map<String, Object>> getUserMusicStatus(
            @PathVariable Long musicId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MusicConstants.LOG_GET_STATUS, userId, musicId);

        Integer status = musicService.getUserMusicStatus(userId, musicId);

        Map<String, Object> result = new HashMap<>();
        result.put("musicId", musicId);
        result.put("status", status);
        result.put("statusDesc", getStatusDesc(status));

        return ResultVO.success(result);
    }

    /**
     * 获取用户状态音乐列表
     */
    @GetMapping("/status/list/{status}")
    @ApiOperation("获取用户状态音乐列表")
    public ResultVO<Map<String, Object>> getUserMusicListByStatus(
            @ApiParam(value = "状态：1-想听，2-在听，3-听过，0-全部")
            @PathVariable Integer status,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("获取用户状态音乐列表，userId: {}, status: {}", userId, status);

        List<MusicVO> list = musicService.getUserMusicListByStatus(userId, status, pageQueryDTO);
        Long total = musicService.getUserMusicCountByStatus(userId, status);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageQueryDTO.getPageNum());
        result.put("pageSize", pageQueryDTO.getPageSize());
        result.put("pages", (int) Math.ceil((double) total / pageQueryDTO.getPageSize()));

        return ResultVO.success(result);
    }

    /**
     * 获取音乐统计数据
     */
    @GetMapping("/stats/{musicId}")
    @ApiOperation("获取音乐统计数据")
    public ResultVO<Map<String, Object>> getMusicStats(
            @PathVariable Long musicId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(MusicConstants.LOG_GET_STATS, userId, musicId);

        Map<String, Object> stats = musicService.getMusicStats(musicId);
        return ResultVO.success(stats);
    }

    /**
     * 获取榜单名称
     */
    private String getChartName(String chartType) {
        switch (chartType) {
            case MusicConstants.CHART_TYPE_HOT:
                return MusicConstants.CHART_NAME_HOT;
            case MusicConstants.CHART_TYPE_SOAR:
                return MusicConstants.CHART_NAME_SOAR;
            case MusicConstants.CHART_TYPE_NEW:
                return MusicConstants.CHART_NAME_NEW;
            default:
                return "音乐榜单";
        }
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return MusicConstants.STATUS_DESC_NONE;
        switch (status) {
            case 1: return MusicConstants.STATUS_DESC_WANT;
            case 2: return MusicConstants.STATUS_DESC_LISTENING;
            case 3: return MusicConstants.STATUS_DESC_LISTENED;
            default: return MusicConstants.STATUS_DESC_NONE;
        }
    }

    /**
     * 清除音乐相关所有缓存
     */
    private void clearMusicCache(Long musicId) {
        // 清除详情缓存
        String detailCacheKey = RedisConstant.MUSIC_DETAIL_PREFIX + musicId;
        stringRedisTemplate.delete(detailCacheKey);
        log.info("清除音乐详情缓存，key：{}", detailCacheKey);

        // 清除评论缓存
        String commentCachePattern = RedisConstant.MUSIC_COMMENT_PREFIX + musicId + ":*";
        java.util.Set<String> keys = stringRedisTemplate.keys(commentCachePattern);
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
            log.info("清除音乐评论缓存，keys：{}", keys);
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
