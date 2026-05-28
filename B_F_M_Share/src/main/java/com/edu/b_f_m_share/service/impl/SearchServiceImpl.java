package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.SearchConstants;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.mapper.SearchMapper;
import com.edu.b_f_m_share.service.SearchService;
import com.edu.b_f_m_share.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 搜索服务实现类
 */
@Slf4j
@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private SearchMapper searchMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public List<String> getSuggestions(String keyword) {
        List<String> suggestions = new ArrayList<>();

        // 从各个模块获取搜索建议，每个模块限制5条
        suggestions.addAll(searchMapper.selectMomentSuggestions(keyword, 5));
        suggestions.addAll(searchMapper.selectUserSuggestions(keyword, 5));
        suggestions.addAll(searchMapper.selectBookSuggestions(keyword, 5));
        suggestions.addAll(searchMapper.selectMovieSuggestions(keyword, 5));
        suggestions.addAll(searchMapper.selectMusicSuggestions(keyword, 5));

        // 去重并限制数量
        return suggestions.stream()
                .distinct()
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    public SearchResultVO search(String keyword, Long userId, PageQueryDTO pageQueryDTO) {
        // 记录搜索关键词
        recordSearchKeyword(userId, keyword);

        SearchResultVO result = new SearchResultVO();
        result.setKeyword(keyword);
        result.setPageNum(pageQueryDTO.getPageNum());
        result.setPageSize(pageQueryDTO.getPageSize());

        // 计算偏移量
        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        // 搜索动态
        List<MomentSimpleVO> moments = searchMapper.searchMoments(keyword, userId, offset, limit);
        Long momentTotal = searchMapper.countSearchMoments(keyword);
        result.setMoments(moments);
        result.setMomentTotal(momentTotal);

        // 搜索用户 - 使用包含好友状态的查询方法
        List<UserSimpleVO> users = searchMapper.searchUsersForFriend(keyword, userId, offset, limit);
        Long userTotal = searchMapper.countSearchUsersForFriend(keyword);
        result.setUsers(users);
        result.setUserTotal(userTotal);

        // 搜索图书
        List<BookSimpleVO> books = searchMapper.searchBooks(keyword, userId, offset, limit);
        Long bookTotal = searchMapper.countSearchBooks(keyword);
        // 设置用户状态描述
        books.forEach(book -> {
            if (book.getUserStatus() != null) {
                book.setUserStatusDesc(getBookStatusDesc(book.getUserStatus()));
            }
        });
        result.setBooks(books);
        result.setBookTotal(bookTotal);

        // 搜索电影
        List<FilmSimpleVO> movies = searchMapper.searchMovies(keyword, userId, offset, limit);
        Long movieTotal = searchMapper.countSearchMovies(keyword);
        // 设置用户状态描述
        movies.forEach(movie -> {
            if (movie.getUserStatus() != null) {
                movie.setUserStatusDesc(getMovieStatusDesc(movie.getUserStatus()));
            }
        });
        result.setMovies(movies);
        result.setMovieTotal(movieTotal);

        // 搜索音乐
        List<MusicSimpleVO> musics = searchMapper.searchMusics(keyword, userId, offset, limit);
        Long musicTotal = searchMapper.countSearchMusics(keyword);
        // 设置用户状态描述
        musics.forEach(music -> {
            if (music.getUserStatus() != null) {
                music.setUserStatusDesc(getMusicStatusDesc(music.getUserStatus()));
            }
        });
        result.setMusics(musics);
        result.setMusicTotal(musicTotal);

        // 判断是否有更多
        long totalCount = momentTotal + userTotal + bookTotal + movieTotal + musicTotal;
        boolean hasMore = (offset + limit) < totalCount;
        result.setHasMore(hasMore);

        return result;
    }

    @Override
    public List<String> getHotKeywords() {
        // 从Redis中获取热门搜索词（按搜索次数排序）
        Set<ZSetOperations.TypedTuple<String>> hotSet = redisTemplate.opsForZSet()
                .reverseRangeWithScores(SearchConstants.REDIS_HOT_SEARCH_KEY, 0, 9);

        if (hotSet == null || hotSet.isEmpty()) {
            return Collections.emptyList();
        }

        return hotSet.stream()
                .map(ZSetOperations.TypedTuple::getValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<HotSearchVO> getHotKeywordsDetail() {
        // 从Redis中获取热门搜索词详情
        Set<ZSetOperations.TypedTuple<String>> hotSet = redisTemplate.opsForZSet()
                .reverseRangeWithScores(SearchConstants.REDIS_HOT_SEARCH_KEY, 0, 9);

        if (hotSet == null || hotSet.isEmpty()) {
            return Collections.emptyList();
        }

        List<HotSearchVO> result = new ArrayList<>();
        int rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : hotSet) {
            HotSearchVO vo = new HotSearchVO();
            vo.setKeyword(tuple.getValue());
            vo.setSearchCount(tuple.getScore() != null ? tuple.getScore().intValue() : 0);
            vo.setRank(rank++);
            result.add(vo);
        }

        return result;
    }

    @Override
    public List<String> getSearchHistory(Long userId) {
        String key = SearchConstants.REDIS_SEARCH_HISTORY_KEY + userId;
        List<String> history = redisTemplate.opsForList().range(key, 0, -1);
        return history != null ? history : Collections.emptyList();
    }

    @Override
    public void clearSearchHistory(Long userId) {
        String key = SearchConstants.REDIS_SEARCH_HISTORY_KEY + userId;
        redisTemplate.delete(key);
    }

    @Override
    public void deleteSearchHistory(Long userId, String keyword) {
        String key = SearchConstants.REDIS_SEARCH_HISTORY_KEY + userId;
        redisTemplate.opsForList().remove(key, 0, keyword);
    }

    @Override
    public Map<String, List<String>> getSearchAdvice(String keyword) {
        Map<String, List<String>> advice = new HashMap<>();

        // 按类型获取搜索建议
        advice.put("moments", searchMapper.selectMomentSuggestions(keyword, 3));
        advice.put("users", searchMapper.selectUserSuggestions(keyword, 3));
        advice.put("books", searchMapper.selectBookSuggestions(keyword, 3));
        advice.put("movies", searchMapper.selectMovieSuggestions(keyword, 3));
        advice.put("musics", searchMapper.selectMusicSuggestions(keyword, 3));

        return advice;
    }

    @Override
    public void recordSearchKeyword(Long userId, String keyword) {
        try {
            // 记录到热门搜索（使用有序集合，搜索次数作为分数）
            redisTemplate.opsForZSet().incrementScore(
                    SearchConstants.REDIS_HOT_SEARCH_KEY, keyword, 1);

            // 记录用户搜索历史
            String historyKey = SearchConstants.REDIS_SEARCH_HISTORY_KEY + userId;

            // 移除已存在的相同关键词
            redisTemplate.opsForList().remove(historyKey, 0, keyword);

            // 将新关键词插入列表头部
            redisTemplate.opsForList().leftPush(historyKey, keyword);

            // 限制列表长度
            redisTemplate.opsForList().trim(historyKey, 0,
                    SearchConstants.MAX_SEARCH_HISTORY - 1);

            // 设置过期时间（30天）
            redisTemplate.expire(historyKey, 30, TimeUnit.DAYS);

        } catch (Exception e) {
            log.error("记录搜索关键词失败", e);
        }
    }

    // ====================== 新增：专门搜索用户的方法 ======================

    @Override
    public List<UserSimpleVO> searchUsers(String keyword, Long userId, PageQueryDTO pageQueryDTO) {
        log.info("专门搜索用户，用户ID：{}，关键词：{}，页码：{}，页大小：{}",
                userId, keyword, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        // 记录搜索关键词
        recordSearchKeyword(userId, keyword);

        // 调用Mapper中专门为好友搜索优化的方法
        List<UserSimpleVO> userList = searchMapper.searchUsersForFriend(keyword, userId, offset, limit);

        // 设置好友状态描述
        userList.forEach(user -> {
            if (user.getIsFriend() != null && user.getIsFriend()) {
                user.setFriendStatusDesc("已是好友");
            } else if (user.getHasPendingRequest() != null && user.getHasPendingRequest()) {
                user.setFriendStatusDesc("待确认");
            } else {
                user.setFriendStatusDesc("可添加");
            }
        });

        return userList;
    }

    @Override
    public Long countSearchUsers(String keyword) {
        return searchMapper.countSearchUsersForFriend(keyword);
    }

    /**
     * 获取图书状态描述
     */
    private String getBookStatusDesc(Integer status) {
        if (status == null || status == 0) return "未标记";
        switch (status) {
            case 1: return "想读";
            case 2: return "在读";
            case 3: return "已读";
            default: return "未标记";
        }
    }

    /**
     * 获取电影状态描述
     */
    private String getMovieStatusDesc(Integer status) {
        if (status == null || status == 0) return "未标记";
        switch (status) {
            case 1: return "想看";
            case 2: return "在看";
            case 3: return "已看";
            default: return "未标记";
        }
    }

    /**
     * 获取音乐状态描述
     */
    private String getMusicStatusDesc(Integer status) {
        if (status == null || status == 0) return "未标记";
        switch (status) {
            case 1: return "想听";
            case 2: return "在听";
            case 3: return "听过";
            default: return "未标记";
        }
    }
}