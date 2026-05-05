package cn.edu.hubu.foodrecommendationsystem.common;

import java.util.*;

/**
 * 预设兴趣标签（无独立表时由后端提供；后续可改为读库或配置）
 */
public final class TagPresetData {

    private TagPresetData() {
    }

    public static Map<String, List<String>> preset() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("cuisine", Arrays.asList(
                "家常菜", "川菜", "粤菜", "湘菜", "鲁菜", "苏菜", "浙菜", "闽菜", "徽菜",
                "日料", "韩餐", "西餐", "烘焙", "甜品", "减脂餐", "素食"
        ));
        map.put("taste", Arrays.asList(
                "清淡", "麻辣", "酸甜", "咸鲜", "香辣", "重口", "微辣"
        ));
        map.put("taboo", Arrays.asList(
                "海鲜过敏", "花生过敏", "乳糖不耐受", "不吃香菜", "不吃内脏", "低糖", "低盐", "清真"
        ));
        return Collections.unmodifiableMap(map);
    }
}
