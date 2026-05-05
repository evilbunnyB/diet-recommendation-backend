package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.mapper.FavoriteMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.service.FavoriteService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Resource
    private FavoriteMapper favoriteMapper;

    @Resource
    private FoodMapper foodMapper;

    @Override
    public void addFavorite(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }

        // 必须是已审核通过的美食才允许收藏
        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new RuntimeException("美食不存在");
        }
        if (!"approved".equalsIgnoreCase(food.getStatus())) {
            throw new RuntimeException("该美食尚未通过审核，无法收藏");
        }

        int already = favoriteMapper.countByUserIdAndFoodId(currentUserId, foodId);
        if (already > 0) {
            throw new RuntimeException("已收藏");
        }

        LocalDateTime now = LocalDateTime.now();
        favoriteMapper.insertFavorite(currentUserId, foodId, now);
    }

    @Override
    public void removeFavorite(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }

        int already = favoriteMapper.countByUserIdAndFoodId(currentUserId, foodId);
        if (already <= 0) {
            throw new RuntimeException("未收藏");
        }

        int deleted = favoriteMapper.deleteByUserIdAndFoodId(currentUserId, foodId);
        if (deleted <= 0) {
            throw new RuntimeException("取消收藏失败");
        }
    }

    @Override
    public Map<String, Object> list(Integer page, Integer pageSize, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }

        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;

        List<Food> foods = favoriteMapper.selectFavoriteFoodsByUserId(currentUserId, offset, size);
        Long total = favoriteMapper.countFavoriteFoodsByUserId(currentUserId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", foods);
        result.put("total", total == null ? 0L : total);
        result.put("page", currentPage);
        result.put("pageSize", size);
        return result;
    }

    @Override
    public boolean check(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        return favoriteMapper.countByUserIdAndFoodId(currentUserId, foodId) > 0;
    }
}

