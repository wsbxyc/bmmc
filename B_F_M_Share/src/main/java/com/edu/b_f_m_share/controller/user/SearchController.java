package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.SearchConstants;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.SearchService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.HotSearchVO;
import com.edu.b_f_m_share.vo.ResultVO;
import com.edu.b_f_m_share.vo.SearchResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 搜索功能控制器
 * 对应需求：006（搜索功能）
 * 提供统一的搜索框，返回综合结果，类似豆瓣的搜索体验
 */
@Slf4j
@RestController
@RequestMapping("/search")
@Api(tags = "搜索功能接口")
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * 自动补全提示
     * 对应需求：006（搜索自动补全提示）
     */
    @GetMapping("/suggest")
    @ApiOperation("搜索自动补全")
    public ResultVO<List<String>> getSuggestions(
            @ApiParam(value = "搜索关键词", required = true) @RequestParam String keyword,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(SearchConstants.LOG_GET_SUGGESTIONS, userId, keyword);

        // 关键词长度小于2时返回空列表
        if (keyword == null || keyword.trim().length() < 2) {
            return ResultVO.success(Collections.emptyList());
        }

        List<String> suggestions = searchService.getSuggestions(keyword);
        return ResultVO.success(suggestions);
    }

    /**
     * 统一搜索（类似豆瓣的单一搜索框）
     * 输入关键词，返回所有类型的结果（动态、用户、图书、电影、音乐）
     */
    @GetMapping
    @ApiOperation("统一搜索")
    public ResultVO<SearchResultVO> search(
            @ApiParam(value = "搜索关键词", required = true) @RequestParam String keyword,
            @Valid PageQueryDTO pageQueryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        pageQueryDTO.checkSortType();

        log.info(SearchConstants.LOG_SEARCH,
                userId, keyword, pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize());

        // 参数校验
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResultVO.fail("搜索关键词不能为空");
        }

        SearchResultVO searchResult = searchService.search(keyword, userId, pageQueryDTO);

        if (searchResult == null) {
            return ResultVO.fail("搜索失败");
        }

        return ResultVO.success(searchResult);
    }

    /**
     * 热门搜索关键词
     */
    @GetMapping("/hot")
    @ApiOperation("获取热门搜索词")
    public ResultVO<List<String>> getHotKeywords(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info(SearchConstants.LOG_GET_HOT, userId);

        List<String> hotKeywords = searchService.getHotKeywords();
        return ResultVO.success(hotKeywords);
    }

    /**
     * 获取热门搜索词（带搜索次数）
     */
    @GetMapping("/hot/detail")
    @ApiOperation("获取热门搜索词详情")
    public ResultVO<List<HotSearchVO>> getHotKeywordsDetail(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info("获取热门搜索词详情，用户ID：{}", userId);

        List<HotSearchVO> hotKeywords = searchService.getHotKeywordsDetail();
        return ResultVO.success(hotKeywords);
    }

    /**
     * 搜索历史
     */
    @GetMapping("/history")
    @ApiOperation("获取搜索历史")
    public ResultVO<List<String>> getSearchHistory(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info(SearchConstants.LOG_GET_HISTORY, userId);

        List<String> history = searchService.getSearchHistory(userId);
        return ResultVO.success(history);
    }

    /**
     * 清除搜索历史
     */
    @DeleteMapping("/history")
    @ApiOperation("清除搜索历史")
    public ResultVO<Void> clearSearchHistory(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        log.info(SearchConstants.LOG_CLEAR_HISTORY, userId);

        searchService.clearSearchHistory(userId);
        return ResultVO.success(SearchConstants.MSG_CLEAR_HISTORY_SUCCESS);
    }

    /**
     * 删除单条搜索历史
     */
    @DeleteMapping("/history/{keyword}")
    @ApiOperation("删除单条搜索历史")
    public ResultVO<Void> deleteSearchHistory(
            @ApiParam(value = "搜索关键词", required = true) @PathVariable String keyword,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("删除单条搜索历史，用户ID：{}，关键词：{}", userId, keyword);

        searchService.deleteSearchHistory(userId, keyword);
        return ResultVO.success("搜索历史已删除");
    }

    /**
     * 获取搜索建议（带类型）
     */
    @GetMapping("/advice")
    @ApiOperation("获取搜索建议（带类型）")
    public ResultVO<Map<String, List<String>>> getSearchAdvice(
            @ApiParam(value = "搜索关键词", required = true) @RequestParam String keyword,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info("获取搜索建议，用户ID：{}，关键词：{}", userId, keyword);

        if (keyword == null || keyword.trim().length() < 2) {
            return ResultVO.success(new HashMap<>());
        }

        Map<String, List<String>> advice = searchService.getSearchAdvice(keyword);
        return ResultVO.success(advice);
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