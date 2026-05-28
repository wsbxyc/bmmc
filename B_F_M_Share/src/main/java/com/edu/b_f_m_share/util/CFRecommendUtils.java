package com.edu.b_f_m_share.util;

import com.edu.b_f_m_share.entity.Comment;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 协同过滤推荐算法工具类
 */
public class CFRecommendUtils {

    /**
     * 基于用户的协同过滤推荐算法
     *
     * @param userId          当前用户ID
     * @param allComments     所有的评分记录
     * @param recommendLimit  推荐数量
     * @return 推荐的项目ID列表
     */
    public static List<Long> userBasedCollaborativeFiltering(Long userId, List<Comment> allComments, int recommendLimit) {
        if (allComments == null || allComments.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. 构建 用户-项目评分矩阵
        // Map<UserId, Map<TargetId, Rating>>
        Map<Long, Map<Long, Integer>> userItemRatings = new HashMap<>();
        for (Comment comment : allComments) {
            userItemRatings
                    .computeIfAbsent(comment.getUserId(), k -> new HashMap<>())
                    .put(comment.getTargetId(), comment.getRating());
        }

        // 如果当前用户没有任何评分记录，无法计算相似度，直接返回空
        Map<Long, Integer> targetUserRatings = userItemRatings.get(userId);
        if (targetUserRatings == null || targetUserRatings.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 计算当前用户与其他用户的皮尔逊相关系数(Pearson Correlation)或余弦相似度(Cosine Similarity)
        // 这里使用余弦相似度
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Integer>> entry : userItemRatings.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(userId)) {
                continue;
            }
            Map<Long, Integer> otherUserRatings = entry.getValue();
            double similarity = calculateCosineSimilarity(targetUserRatings, otherUserRatings);
            if (similarity > 0) {
                userSimilarities.put(otherUserId, similarity);
            }
        }

        // 3. 找出最相似的 Top N 用户 (这里取前10个)
        List<Map.Entry<Long, Double>> topSimilarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        // 4. 根据相似用户的评分预测当前用户对未看过项目的评分
        // 预测公式: P(u,i) = sum(sim(u,v) * R(v,i)) / sum(sim(u,v))
        Map<Long, Double> itemScoreSum = new HashMap<>();
        Map<Long, Double> itemSimSum = new HashMap<>();

        for (Map.Entry<Long, Double> simUser : topSimilarUsers) {
            Long simUserId = simUser.getKey();
            Double similarity = simUser.getValue();
            Map<Long, Integer> simUserRatings = userItemRatings.get(simUserId);

            for (Map.Entry<Long, Integer> itemRating : simUserRatings.entrySet()) {
                Long targetId = itemRating.getKey();
                Integer rating = itemRating.getValue();

                // 排除当前用户已经评过分的项目
                if (!targetUserRatings.containsKey(targetId)) {
                    itemScoreSum.put(targetId, itemScoreSum.getOrDefault(targetId, 0.0) + similarity * rating);
                    itemSimSum.put(targetId, itemSimSum.getOrDefault(targetId, 0.0) + similarity);
                }
            }
        }

        // 计算预测评分
        Map<Long, Double> predictedRatings = new HashMap<>();
        for (Long targetId : itemScoreSum.keySet()) {
            double predictedRating = itemScoreSum.get(targetId) / itemSimSum.get(targetId);
            predictedRatings.put(targetId, predictedRating);
        }

        // 5. 按预测评分降序排序，取前 recommendLimit 个项目
        return predictedRatings.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(recommendLimit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算两个用户的余弦相似度
     */
    private static double calculateCosineSimilarity(Map<Long, Integer> ratings1, Map<Long, Integer> ratings2) {
        Set<Long> commonItems = new HashSet<>(ratings1.keySet());
        commonItems.retainAll(ratings2.keySet());

        if (commonItems.isEmpty()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (Long itemId : commonItems) {
            dotProduct += ratings1.get(itemId) * ratings2.get(itemId);
        }

        for (Integer rating : ratings1.values()) {
            norm1 += rating * rating;
        }

        for (Integer rating : ratings2.values()) {
            norm2 += rating * rating;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
