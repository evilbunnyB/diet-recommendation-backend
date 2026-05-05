package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.entity.Rating;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.RatingMapper;
import cn.edu.hubu.foodrecommendationsystem.service.RatingService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RatingServiceImpl implements RatingService {

    @Resource
    private RatingMapper ratingMapper;

    @Resource
    private FoodMapper foodMapper;

    @Override
    public void addOrUpdate(Integer foodId, Integer score, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        if (score == null || score < 1 || score > 5) {
            throw new RuntimeException("评分必须为1-5");
        }

        // 只允许对已审核通过的美食评分
        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new RuntimeException("美食不存在");
        }
        if (!"approved".equalsIgnoreCase(food.getStatus())) {
            throw new RuntimeException("该美食尚未通过审核，无法评分");
        }

        ratingMapper.insertOrUpdate(currentUserId, foodId, score, LocalDateTime.now());
    }

    @Override
    public Double avg(Integer foodId) {
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        Double avg = ratingMapper.avgScoreByFoodId(foodId);
        return avg == null ? 0.0 : avg;
    }

    @Override
    public Integer myScore(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        Rating rating = ratingMapper.selectByUserIdAndFoodId(currentUserId, foodId);
        return rating == null ? null : rating.getScore();
    }

    @Override
    public Map<String, Object> getUserRatings(Integer userId, Integer page, Integer pageSize) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;
        
        List<Map<String, Object>> records = ratingMapper.selectUserRatingsPage(userId, offset, size);
        Long total = ratingMapper.countUserRatings(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        return result;
    }

    @Override
    public Map<String, Object> getAdminUserRatings(Integer targetUserId, Integer page, Integer pageSize) {
        if (targetUserId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;
        
        List<Map<String, Object>> records = ratingMapper.selectUserRatingsPage(targetUserId, offset, size);
        Long total = ratingMapper.countUserRatings(targetUserId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        return result;
    }

    @Override
    public void deleteRating(Integer id, Integer userId) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (id == null) {
            throw new RuntimeException("评分ID不能为空");
        }
        // 验证评分是否属于当前用户
        Rating rating = ratingMapper.selectById(id);
        if (rating == null) {
            throw new RuntimeException("评分不存在");
        }
        if (!userId.equals(rating.getUserId())) {
            throw new RuntimeException("无权删除他人的评分");
        }
        ratingMapper.deleteById(id);
    }
}

