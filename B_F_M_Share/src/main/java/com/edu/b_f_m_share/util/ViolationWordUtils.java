package com.edu.b_f_m_share.util;

import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 违禁词检测工具类
 */
public class ViolationWordUtils {

    // 预设违禁词列表（更真实的词库）
    private static final List<String> VIOLATION_WORDS = Arrays.asList(
            // --- 涉黄 ---
            "色情", "淫秽", "裸聊", "裸露", "三级片", "AV", "强奸", "乱伦", "援助交际", "约炮", "一夜情", "卖淫", "嫖娼",
            "SM", "性虐", "幼女", "童颜巨乳", "成人电影", "激情视频", "AV女优", "色情网站", "淫荡", "肉欲", "性交易",

            // --- 赌博 ---
            "赌博", "六合彩", "时时彩", "百家乐", "老虎机", "地下钱庄", "洗钱", "网络博彩", "赌球", "赌马", "开奖", "私彩",
            "澳门赌场", "真人视讯", "炸金花", "斗地主赢钱", "德州扑克", "非法集资",

            // --- 毒品 ---
            "毒品", "海洛因", "冰毒", "K粉", "摇头丸", "大麻", "可卡因", "吗啡", "鸦片", "制毒", "贩毒", "吸毒", "致幻剂",
            "迷魂药", "听话水", "乖乖水", "迷奸药",

            // --- 暴力/恐怖/枪支 ---
            "暴力", "恐怖", "杀人", "自杀", "自残", "虐待", "枪支", "弹药", "炸弹", "雷管", "管制刀具", "黑社会", "砍人",
            "血腥", "恐怖袭击", "人肉炸弹", "伊斯兰国", "ISIS", "基地组织", "东突", "藏独", "疆独", "港独", "台独",

            // --- 诈骗/广告 ---
            "诈骗", "刷单", "兼职", "代开发票", "办证", "刻章", "监听", "定位", "私家侦探", "追债", "讨债", "高利贷",
            "裸贷", "校园贷", "套现", "信用卡提额", "代孕", "捐卵", "卖肾", "买卖人口", "微信加人", "加微信", "微商",

            // --- 辱骂/攻击 ---
            "傻逼", "弱智", "脑残", "智障", "白痴", "变态", "死全家", "去死", "滚蛋", "废物", "垃圾", "畜生", "杂种",
            "狗日的", "妈的", "他妈的", "草泥马", "操你妈", "尼玛", "SB", "NMSL", "CNM", "王八蛋",

            // --- 政治敏感 (示例) ---
            "反动", "暴动", "动乱", "颠覆", "邪教", "法轮功", "全能神", "独裁", "专制", "贪官", "腐败", "行贿", "受贿"
    );

    /**
     * 检测内容是否包含违禁词
     * @param content 待检测内容
     * @return true=包含违禁词，false=不包含
     */
    public static boolean containsViolation(String content) {
        if (!StringUtils.hasText(content)) {
            return false;
        }
        for (String word : VIOLATION_WORDS) {
            if (content.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取内容中的违禁词
     * @param content 待检测内容
     * @return 违禁词列表，逗号分隔
     */
    public static String extractViolationWords(String content) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        List<String> foundWords = new ArrayList<>();
        for (String word : VIOLATION_WORDS) {
            if (content.contains(word)) {
                foundWords.add(word);
            }
        }
        if (foundWords.isEmpty()) {
            return null;
        }
        return String.join(",", foundWords);
    }
}
