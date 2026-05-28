package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.FilmConstants;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.dto.FilmActionDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Film;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.mapper.FilmMapper;
import com.edu.b_f_m_share.service.FilmService;
import com.edu.b_f_m_share.util.CFRecommendUtils;
import com.edu.b_f_m_share.vo.FilmVO;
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
 * 电影服务实现类
 */
@Slf4j
@Service
public class FilmServiceImpl implements FilmService {

    @Autowired
    private FilmMapper filmMapper;
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String FILM_CHART_CACHE_KEY = "film:chart:";
    private static final String FILM_DETAIL_CACHE_KEY = "film:detail:";
    private static final String FILM_STATS_CACHE_KEY = "film:stats:";
    private static final long CACHE_EXPIRE_MINUTES = 30;

    @Override
    public List<FilmVO> getFilmChart(Long userId, String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String cacheKey = FILM_CHART_CACHE_KEY + chartType + ":" + offset + ":" + pageQueryDTO.getPageSize();

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                List<Film> cachedFilmList = JSON.parseObject((String) cachedData, new TypeReference<List<Film>>(){});
                return cachedFilmList.stream()
                        .map(film -> convertToVO(film, userId))
                        .collect(Collectors.toList());
            } else if (cachedData instanceof List) {
                 return ((List<Film>) cachedData).stream()
                        .map(film -> convertToVO(film, userId))
                        .collect(Collectors.toList());
            }
        }

        List<Film> filmList = filmMapper.getFilmChart(chartType, offset, pageQueryDTO.getPageSize());

        // 3. 存入缓存
        if (!filmList.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(filmList), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return filmList.stream()
                .map(film -> convertToVO(film, userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<FilmVO> getRecommendFilms(Long userId) {
        int limit = 10;
        List<Film> recommendFilms = new ArrayList<>();
        
        // 1. 获取所有电影评分数据 (targetType = 2)
        List<Comment> allComments = commentMapper.getAllRatingsByTargetType(2);
        
        // 2. 基于用户的协同过滤推荐
        List<Long> recommendIds = CFRecommendUtils.userBasedCollaborativeFiltering(userId, allComments, limit);
        
        // 3. 根据推荐ID获取电影信息
        if (recommendIds != null && !recommendIds.isEmpty()) {
            for (Long id : recommendIds) {
                Film film = filmMapper.getById(id);
                if (film != null) {
                    recommendFilms.add(film);
                }
            }
        }
        
        // 4. 如果推荐数量不足，使用随机推荐补齐
        if (recommendFilms.size() < limit) {
            int remain = limit - recommendFilms.size();
            List<Film> randomFilms = filmMapper.getRecommendFilms(limit); // 多取一点防止重复
            for (Film film : randomFilms) {
                if (recommendFilms.size() >= limit) break;
                // 防止重复添加
                boolean exists = recommendFilms.stream().anyMatch(f -> f.getId().equals(film.getId()));
                if (!exists) {
                    recommendFilms.add(film);
                }
            }
        }
        
        return recommendFilms.stream()
                .map(film -> convertToVO(film, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getFilmChartTotal(String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }
        return filmMapper.getFilmChartTotal(chartType);
    }

    @Override
    public FilmVO getFilmDetail(Long userId, Long filmId) {
        if (filmId == null) {
            throw BusinessException.paramError("电影ID不能为空");
        }

        String cacheKey = FILM_DETAIL_CACHE_KEY + filmId;
        Film film = null;

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                film = JSON.parseObject((String) cachedData, Film.class);
            } else if (cachedData instanceof Film) {
                film = (Film) cachedData;
            } else {
                 film = JSON.parseObject(JSON.toJSONString(cachedData), Film.class);
            }
        } else {
            // 2. 缓存未命中，查数据库
            film = filmMapper.getById(filmId);
            if (film == null) {
                throw BusinessException.resourceNotFound("电影不存在");
            }
            // 3. 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(film), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return convertToVO(film, userId);
    }

    @Override
    public List<FilmVO> getFilmsByCategory(Long userId, String category, PageQueryDTO pageQueryDTO) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Film> filmList = filmMapper.getFilmsByCategory(category, offset, pageQueryDTO.getPageSize());

        return filmList.stream()
                .map(film -> convertToVO(film, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getFilmsCountByCategory(String category, PageQueryDTO pageQueryDTO) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }
        return filmMapper.getFilmsCountByCategory(category);
    }



    @Transactional(rollbackFor = Exception.class)
    public void publishFilmComment(Long userId, FilmActionDTO filmActionDTO) {
        // 1. 调用通用评论服务发布评论（允许只评分不写评论）
        boolean hasContent = filmActionDTO.getContent() != null && !filmActionDTO.getContent().trim().isEmpty();
        boolean hasRating = filmActionDTO.getRating() != null && filmActionDTO.getRating() > 0;
        
        if (hasContent || hasRating) {
            CommentDTO commentDTO = CommentDTO.builder()
                    .userId(userId)
                    .targetType(2) // 2-电影
                    .targetId(filmActionDTO.getFilmId())
                    .commentContent(filmActionDTO.getContent())
                    .rating(filmActionDTO.getRating())
                    .syncToMoment(filmActionDTO.getSyncToMoment())
                    .momentVisibility(filmActionDTO.getMomentVisibility())
                    .build();

            // 发布评论（Service内部已处理违禁词检测）
            try {
                CommentVO commentVO = commentService.publishComment(commentDTO);

                // 2. 如果评论审核不通过，记录日志
                if (commentVO.getAuditStatus() != null && commentVO.getAuditStatus() == 0) {
                    log.info("评论包含违禁词需审核，暂不更新电影统计信息（由定时任务或审核通过后更新），用户ID：{}，电影ID：{}", 
                            userId, filmActionDTO.getFilmId());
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

        // 3. 更新用户电影状态（状态更新不受评论审核影响）
        updateUserFilmStatus(userId, filmActionDTO.getFilmId(), filmActionDTO.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserFilmStatus(Long userId, Long filmId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (filmId == null) {
            throw BusinessException.paramError("电影ID不能为空");
        }

        Film film = filmMapper.getById(filmId);
        if (film == null) {
            throw BusinessException.resourceNotFound("电影不存在");
        }

        if (status != null && status != FilmConstants.USER_STATUS_NONE) {
            if (status < FilmConstants.USER_STATUS_WANT || status > FilmConstants.USER_STATUS_WATCHED) {
                throw BusinessException.paramError("无效的状态值，状态必须为1-想看，2-在看，3-看过，0-取消标记");
            }
        }

        Integer currentStatus = filmMapper.getUserFilmStatus(userId, filmId);

        try {
            if (status == null || status == FilmConstants.USER_STATUS_NONE) {
                if (currentStatus != null && currentStatus != FilmConstants.USER_STATUS_NONE) {
                    filmMapper.deleteUserFilm(userId, filmId);
                    log.info(FilmConstants.LOG_UPDATE_STATUS, userId, filmId, "取消标记");
                }
            } else {
                if (currentStatus == null || currentStatus == FilmConstants.USER_STATUS_NONE) {
                    filmMapper.insertUserFilm(userId, filmId, status);
                    log.info(FilmConstants.LOG_UPDATE_STATUS, userId, filmId, "新增状态：" + getStatusDesc(status));
                } else {
                    filmMapper.updateUserFilm(userId, filmId, status);
                    log.info(FilmConstants.LOG_UPDATE_STATUS, userId, filmId,
                            "更新状态：" + getStatusDesc(currentStatus) + " -> " + getStatusDesc(status));
                }
            }
        } catch (Exception e) {
            log.error("更新用户电影状态失败，userId：{}，filmId：{}，status：{}", userId, filmId, status, e);
            throw BusinessException.operateFailed("更新电影状态失败");
        }
    }

    @Override
    public Integer getUserFilmStatus(Long userId, Long filmId) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (filmId == null) {
            throw BusinessException.paramError("电影ID不能为空");
        }

        Integer status = filmMapper.getUserFilmStatus(userId, filmId);
        return status != null ? status : FilmConstants.USER_STATUS_NONE;
    }

    @Override
    public List<FilmVO> getUserFilmListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < FilmConstants.USER_STATUS_WANT || status > FilmConstants.USER_STATUS_WATCHED)) {
            throw BusinessException.paramError("无效的状态值");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Film> filmList = filmMapper.getUserFilmListByStatus(
                userId, status, offset, pageQueryDTO.getPageSize());

        return filmList.stream()
                .map(film -> convertToVO(film, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getUserFilmCountByStatus(Long userId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < FilmConstants.USER_STATUS_WANT || status > FilmConstants.USER_STATUS_WATCHED)) {
            throw BusinessException.paramError("无效的状态值");
        }

        return filmMapper.getUserFilmCountByStatus(userId, status);
    }

    @Override
    public Map<String, Object> getFilmStats(Long filmId) {
        if (filmId == null) {
            throw BusinessException.paramError("电影ID不能为空");
        }

        String cacheKey = FILM_STATS_CACHE_KEY + filmId;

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

        // 先检查电影是否存在
        Film film = filmMapper.getById(filmId);
        if (film == null) {
            throw BusinessException.resourceNotFound("电影不存在");
        }

        try {
            // 构建返回的统计信息Map
            Map<String, Object> stats = new HashMap<>();

            // 1. 获取电影基本信息
            stats.put("id", film.getId());
            stats.put("filmName", film.getFilmName());
            stats.put("director", film.getDirector());
            stats.put("actors", film.getActors());
            stats.put("coverUrl", film.getCoverUrl());
            stats.put("releaseDate", film.getReleaseDate());
            stats.put("category", film.getCategory());
            stats.put("duration", film.getDuration());
            stats.put("releaseStatus", film.getReleaseStatus());
            stats.put("releaseStatusDesc", getReleaseStatusDesc(film.getReleaseStatus()));

            // 2. 获取统计信息 - 优先从film表的冗余字段获取
            stats.put("averageScore", film.getAverageScore() != null ? film.getAverageScore() : 0.0);
            stats.put("commentCount", film.getCommentCount() != null ? film.getCommentCount() : 0);

            // 3. 获取实时评论数和平均评分（从评论表）
            try {
                // Integer realtimeCommentCount = filmMapper.getCommentCount(filmId);
                // stats.put("realtimeCommentCount", realtimeCommentCount != null ? realtimeCommentCount : 0);
                stats.put("realtimeCommentCount", film.getCommentCount() != null ? film.getCommentCount() : 0);

                // Double realtimeAvgRating = filmMapper.getAverageRating(filmId);
                // stats.put("realtimeAvgRating", realtimeAvgRating != null ? realtimeAvgRating : 0.0);
                stats.put("realtimeAvgRating", film.getAverageScore() != null ? film.getAverageScore() : 0.0);

                // 获取评分分布
                List<Map<String, Object>> ratingDistribution = filmMapper.getRatingDistribution(filmId);
                stats.put("ratingDistribution", ratingDistribution != null ? ratingDistribution : new java.util.ArrayList<>());
            } catch (Exception e) {
                log.warn("获取电影实时评论统计失败，filmId：{}", filmId, e);
                stats.put("realtimeCommentCount", 0);
                stats.put("realtimeAvgRating", 0.0);
                stats.put("ratingDistribution", new java.util.ArrayList<>());
            }

            // 4. 获取用户状态统计
            try {
                Integer wantCount = filmMapper.getUserCountByStatus(filmId, FilmConstants.USER_STATUS_WANT);
                Integer watchingCount = filmMapper.getUserCountByStatus(filmId, FilmConstants.USER_STATUS_WATCHING);
                Integer watchedCount = filmMapper.getUserCountByStatus(filmId, FilmConstants.USER_STATUS_WATCHED);

                stats.put("wantCount", wantCount != null ? wantCount : 0);
                stats.put("watchingCount", watchingCount != null ? watchingCount : 0);
                stats.put("watchedCount", watchedCount != null ? watchedCount : 0);
            } catch (Exception e) {
                log.warn("获取电影用户状态统计失败，filmId：{}", filmId, e);
                stats.put("wantCount", 0);
                stats.put("watchingCount", 0);
                stats.put("watchedCount", 0);
            }

            // 5. 添加时间信息
            stats.put("createTime", film.getCreateTime());
            stats.put("updateTime", film.getUpdateTime());

            // 补充 ratingCount 字段，前端界面需要
            stats.put("ratingCount", film.getCommentCount() != null ? film.getCommentCount() : 0);
            // 补充 avgScore 字段，前端界面需要
            stats.put("avgScore", film.getAverageScore() != null ? film.getAverageScore() : 0.0);

            // 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(stats), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            return stats;

        } catch (Exception e) {
            log.error("获取电影统计数据失败，filmId：{}", filmId, e);
            throw BusinessException.systemError("获取电影统计数据失败");
        }
    }

    @Override
    public void updateFilmCommentCount(Long filmId, int delta) {
        if (delta > 0) {
            filmMapper.incrementCommentCount(filmId);
        } else {
            filmMapper.decrementCommentCount(filmId);
        }
        clearFilmCache(filmId);
    }

    @Override
    public void updateFilmAverageScore(Long filmId) {
        Double avgRating = filmMapper.getAverageRating(filmId);
        if (avgRating != null) {
            double score = Math.round(avgRating * 10.0) / 10.0;
            filmMapper.updateRating(filmId, score);
        } else {
            filmMapper.updateRating(filmId, 0.0);
        }
        clearFilmCache(filmId);
    }
    /**
     * 清除电影相关的缓存
     */
    private void clearFilmCache(Long filmId) {
        try {
            if (filmId != null) {
                redisTemplate.delete(FILM_DETAIL_CACHE_KEY + filmId);
                redisTemplate.delete(FILM_STATS_CACHE_KEY + filmId);
            }
            java.util.Set<String> chartCacheKeys = redisTemplate.keys(FILM_CHART_CACHE_KEY + "*");
            if (chartCacheKeys != null && !chartCacheKeys.isEmpty()) {
                redisTemplate.delete(chartCacheKeys);
            }
        } catch (Exception e) {
            log.warn("清除电影缓存失败，filmId：{}", filmId, e);
        }
    }

    // ========== 管理员接口 ==========

    @Override
    public Map<String, Object> getFilmListAdmin(PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Film> filmList = filmMapper.getFilmList(offset, pageQueryDTO.getPageSize());
        Long total = filmMapper.getFilmTotal();

        List<FilmVO> voList = filmList.stream()
                .map(film -> convertToVO(film, null))
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", voList);
        result.put("total", total);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveFilm(FilmVO filmVO) {
        Film film = new Film();
        BeanUtils.copyProperties(filmVO, film);
        // 设置默认值
        if (film.getRankType() == null || film.getRankType() == 0) film.setRankType(3);
        if (film.getCommentCount() == null) film.setCommentCount(0);
        if (film.getAverageScore() == null) film.setAverageScore(0.0);
        if (film.getReleaseStatus() == null) film.setReleaseStatus(0);
        filmMapper.insert(film);
        clearFilmCache(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFilm(FilmVO filmVO) {
        if (filmVO.getId() == null) {
            throw BusinessException.paramError("ID不能为空");
        }
        Film film = new Film();
        BeanUtils.copyProperties(filmVO, film);
        filmMapper.update(film);
        clearFilmCache(filmVO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFilm(Long id) {
        filmMapper.delete(id);
        clearFilmCache(id);
    }

    // ========== 私有方法 ==========

    /**
     * 将Film实体转换为FilmVO
     */
    private FilmVO convertToVO(Film film, Long userId) {
        if (film == null) {
            return null;
        }

        FilmVO filmVO = new FilmVO();

        // 使用BeanUtils复制同名属性
        BeanUtils.copyProperties(film, filmVO);

        // 确保评论数量不为null
        if (filmVO.getCommentCount() == null) {
            filmVO.setCommentCount(0);
        }

        // 设置上映状态描述
        filmVO.setReleaseStatusDesc(getReleaseStatusDesc(film.getReleaseStatus()));

        // 设置用户状态
        if (userId != null) {
            try {
                Integer userStatus = filmMapper.getUserFilmStatus(userId, film.getId());
                filmVO.setUserStatus(userStatus != null ? userStatus : FilmConstants.USER_STATUS_NONE);
            } catch (Exception e) {
                log.warn("获取用户电影状态失败，userId：{}，filmId：{}", userId, film.getId());
                filmVO.setUserStatus(FilmConstants.USER_STATUS_NONE);
            }
        } else {
            filmVO.setUserStatus(FilmConstants.USER_STATUS_NONE);
        }

        // 设置各状态的人数统计
        try {
            filmVO.setWantCount(filmMapper.getUserCountByStatus(film.getId(), FilmConstants.USER_STATUS_WANT));
            filmVO.setWatchingCount(filmMapper.getUserCountByStatus(film.getId(), FilmConstants.USER_STATUS_WATCHING));
            filmVO.setWatchedCount(filmMapper.getUserCountByStatus(film.getId(), FilmConstants.USER_STATUS_WATCHED));
        } catch (Exception e) {
            log.warn("获取电影状态统计失败，filmId：{}", film.getId());
            filmVO.setWantCount(0);
            filmVO.setWatchingCount(0);
            filmVO.setWatchedCount(0);
        }

        return filmVO;
    }

    /**
     * 获取上映状态描述
     */
    private String getReleaseStatusDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0:
                return "已下架";
            case 1:
                return "正在上映";
            case 2:
                return "即将上映";
            default:
                return "未知";
        }
    }

    /**
     * 获取用户状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return FilmConstants.STATUS_DESC_NONE;
        switch (status) {
            case 1:
                return FilmConstants.STATUS_DESC_WANT;
            case 2:
                return FilmConstants.STATUS_DESC_WATCHING;
            case 3:
                return FilmConstants.STATUS_DESC_WATCHED;
            default:
                return FilmConstants.STATUS_DESC_NONE;
        }
    }
}
