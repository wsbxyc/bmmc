package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 搜索服务接口
 */
@Service
public interface SearchService {

    /**
     * 获取搜索自动补全提示
     */
    List<String> getSuggestions(String keyword);

    /**
     * 统一搜索
     */
    SearchResultVO search(String keyword, Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取热门搜索词
     */
    List<String> getHotKeywords();

    /**
     * 获取热门搜索词详情
     */
    List<HotSearchVO> getHotKeywordsDetail();

    /**
     * 获取用户搜索历史
     */
    List<String> getSearchHistory(Long userId);

    /**
     * 清除用户搜索历史
     */
    void clearSearchHistory(Long userId);

    /**
     * 删除单条搜索历史
     */
    void deleteSearchHistory(Long userId, String keyword);

    /**
     * 获取搜索建议（带类型）
     */
    Map<String, List<String>> getSearchAdvice(String keyword);

    /**
     * 记录搜索关键词（用于热门搜索统计）
     */
    void recordSearchKeyword(Long userId, String keyword);
    /**
     * 专门搜索用户（用于添加好友）
     * @param keyword 搜索关键词
     * @param userId 当前用户ID
     * @param pageQueryDTO 分页参数
     * @return 用户简略信息列表
     */
    List<UserSimpleVO> searchUsers(String keyword, Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 统计用户搜索结果数量
     * @param keyword 搜索关键词
     * @return 用户总数
     */
    Long countSearchUsers(String keyword);
}