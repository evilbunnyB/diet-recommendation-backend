package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.LikeRecordMapper;
import cn.edu.hubu.foodrecommendationsystem.service.LikeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class LikeServiceImpl implements LikeService {

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Resource
    private FoodMapper foodMapper;

    @Override
    public void add(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }

        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new RuntimeException("美食不存在");
        }
        if (!"approved".equalsIgnoreCase(food.getStatus())) {
            throw new RuntimeException("该美食尚未通过审核，无法点赞");
        }

        int already = likeRecordMapper.countByUserIdAndFoodId(currentUserId, foodId);
        if (already > 0) {
            throw new RuntimeException("已点赞");
        }

        likeRecordMapper.insertLike(currentUserId, foodId, LocalDateTime.now());
    }

    @Override
    public void remove(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }

        int already = likeRecordMapper.countByUserIdAndFoodId(currentUserId, foodId);
        if (already <= 0) {
            throw new RuntimeException("未点赞");
        }

        int deleted = likeRecordMapper.deleteByUserIdAndFoodId(currentUserId, foodId);
        if (deleted <= 0) {
            throw new RuntimeException("取消点赞失败");
        }
    }

    @Override
    public Long count(Integer foodId) {
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        Long total = likeRecordMapper.countByFoodId(foodId);
        return total == null ? 0L : total;
    }

    @Override
    public boolean check(Integer foodId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        return likeRecordMapper.countByUserIdAndFoodId(currentUserId, foodId) > 0;
    }
}
