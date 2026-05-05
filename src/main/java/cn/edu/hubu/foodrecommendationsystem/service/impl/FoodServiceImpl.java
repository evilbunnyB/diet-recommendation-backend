package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.entity.User;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.UserMapper;
import cn.edu.hubu.foodrecommendationsystem.service.FoodService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FoodServiceImpl implements FoodService {

    @Resource
    private FoodMapper foodMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private AdminMapper adminMapper;

    @Override
    public Map<String, Object> list(Integer page,
                                    Integer pageSize,
                                    String keyword,
                                    String category,
                                    String tag,
                                    String uploaderType,
                                    String sort,
                                    String status,
                                    Integer currentUserId) {
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;

        String finalStatus = status;
        if (finalStatus == null || finalStatus.isEmpty()) {
            finalStatus = isAdmin(currentUserId) ? null : "approved";
        }

        Integer queryUserId = currentUserId == null ? 0 : currentUserId;
        List<Food> records = foodMapper.selectPage(offset, size, keyword, category, tag, uploaderType, finalStatus, sort, queryUserId);
        Long total = foodMapper.count(keyword, category, tag, uploaderType, finalStatus);

        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        result.put("page", currentPage);
        result.put("pageSize", size);
        return result;
    }

    @Override
    public Food getById(Integer id, Integer currentUserId) {
        Integer queryUserId = currentUserId == null ? 0 : currentUserId;
        Food food = foodMapper.selectByIdWithDetails(id, queryUserId);
        if (food == null) {
            throw new RuntimeException("美食不存在");
        }
        boolean isOwner = currentUserId != null && food.getUserId() != null && food.getUserId().equals(currentUserId);
        if (!isAdmin(currentUserId) && !"approved".equalsIgnoreCase(food.getStatus()) && !isOwner) {
            throw new RuntimeException("无权限查看该美食");
        }
        
        // 如果美食未审核通过，清空交互相关字段，前端根据这些字段判断是否显示交互功能
        if (!"approved".equalsIgnoreCase(food.getStatus())) {
            food.setRating(0.0);
            food.setFavoriteCount(0L);
            food.setCommentCount(0L);
            food.setIsFavorite(false);
        }
        
        return food;
    }

    @Override
    public Food upload(Food food, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (food == null || food.getName() == null || food.getName().trim().isEmpty()) {
            throw new RuntimeException("美食名称不能为空");
        }
        food.setId(null);
        // 保留控制器中设置的 userId 和 status
        food.setRejectReason(null);
        if (food.getCreatedTime() == null) {
            food.setCreatedTime(LocalDateTime.now());
        }
        foodMapper.insert(food);
        return foodMapper.selectById(food.getId());
    }

    @Override
    public Food adminUpdate(Integer id, Food food, Integer currentUserId) {
        ensureAdmin(currentUserId);
        Food dbFood = foodMapper.selectById(id);
        if (dbFood == null) {
            throw new RuntimeException("美食不存在");
        }
        food.setId(id);
        if (food.getCreatedTime() == null) {
            food.setCreatedTime(dbFood.getCreatedTime());
        }
        foodMapper.update(food);
        return foodMapper.selectById(id);
    }

    @Override
    public Food updateFood(Integer id, Food food, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        Food existFood = foodMapper.selectById(id);
        if (existFood == null) {
            throw new RuntimeException("美食不存在");
        }
        
        boolean isAdmin = isAdmin(currentUserId);
        if (isAdmin) {
            // 管理员可以改任何美食
        } else if (existFood.getUserId() != null && existFood.getUserId().equals(currentUserId) && "rejected".equals(existFood.getStatus())) {
            // 用户只能改自己驳回的美食，改完后状态变为 pending
            food.setStatus("pending");
            food.setRejectReason(null);
        } else {
            throw new RuntimeException("无权限修改");
        }
        
        food.setId(id);
        if (food.getCreatedTime() == null) {
            food.setCreatedTime(existFood.getCreatedTime());
        }
        if (food.getUserId() == null) {
            food.setUserId(existFood.getUserId());
        }
        foodMapper.update(food);
        return foodMapper.selectById(id);
    }

    @Override
    public void adminDelete(Integer id, Integer currentUserId) {
        ensureAdmin(currentUserId);
        Food dbFood = foodMapper.selectById(id);
        if (dbFood == null) {
            throw new RuntimeException("美食不存在");
        }
        foodMapper.deleteById(id);
    }

    @Override
    public void approve(Integer id, Integer currentUserId) {
        ensureAdmin(currentUserId);
        Food dbFood = foodMapper.selectById(id);
        if (dbFood == null) {
            throw new RuntimeException("美食不存在");
        }
        foodMapper.updateStatus(id, "approved", null);
    }

    @Override
    public void reject(Integer id, String rejectReason, Integer currentUserId) {
        ensureAdmin(currentUserId);
        Food dbFood = foodMapper.selectById(id);
        if (dbFood == null) {
            throw new RuntimeException("美食不存在");
        }
        foodMapper.updateStatus(id, "rejected", rejectReason);
    }

    @Override
    public Map<String, Object> getByUserId(Integer userId, Integer page, Integer pageSize, String status) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;

        String finalStatus = status == null ? null : status.trim();
        if (finalStatus != null && finalStatus.isEmpty()) {
            finalStatus = null;
        }

        List<Food> records = foodMapper.selectByUserIdPage(userId, offset, size, finalStatus);
        Long total = foodMapper.countByUserId(userId, finalStatus);

        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        return result;
    }

    private void ensureAdmin(Integer userId) {
        if (!isAdmin(userId)) {
            throw new RuntimeException("仅管理员可操作");
        }
    }

    private boolean isAdmin(Integer userId) {
        if (userId == null) return false;
        // 查 user 表
        User user = userMapper.selectById(userId);
        if (user != null && "admin".equals(user.getRole())) {
            return true;
        }
        // 查 admin 表
        Admin admin = adminMapper.selectById(userId);
        return admin != null;
    }
}
