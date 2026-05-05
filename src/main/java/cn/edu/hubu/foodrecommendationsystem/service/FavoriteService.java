package cn.edu.hubu.foodrecommendationsystem.service;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;

import java.util.Map;

public interface FavoriteService {

    /**
     * 用户收藏美食
     */
    void addFavorite(Integer foodId, Integer currentUserId);

    /**
     * 用户取消收藏
     */
    void removeFavorite(Integer foodId, Integer currentUserId);

    /**
     * 查询当前用户收藏列表（分页）
     */
    Map<String, Object> list(Integer page, Integer pageSize, Integer currentUserId);

    /**
     * 检查某道菜是否已被当前用户收藏
     */
    boolean check(Integer foodId, Integer currentUserId);
}

