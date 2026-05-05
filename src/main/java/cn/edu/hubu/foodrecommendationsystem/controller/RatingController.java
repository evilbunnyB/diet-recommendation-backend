package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.service.RatingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/rating")
public class RatingController {

    @Resource
    private RatingService ratingService;

    @Resource
    private AdminMapper adminMapper;

    /**
     * 用户对美食评分（1-5星），若已评过则更新
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody AddRatingRequest requestBody,
                            HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Integer foodId = requestBody == null ? null : requestBody.getFoodId();
            Integer score = requestBody == null ? null : requestBody.getScore();
            ratingService.addOrUpdate(foodId, score, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询某道菜的平均分（公开）
     */
    @GetMapping("/avg/{foodId}")
    public Result<Double> avg(@PathVariable Integer foodId) {
        try {
            Double avg = ratingService.avg(foodId);
            return Result.success(avg);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询当前用户对某道菜的评分
     */
    @GetMapping("/my/{foodId}")
    public Result<Integer> my(@PathVariable Integer foodId, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Integer score = ratingService.myScore(foodId, userId);
            return Result.success(score);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户评分列表
     */
    @GetMapping("/user")
    public Result<Map<String, Object>> getUserRatings(@RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "6") Integer size,
                                                    HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Map<String, Object> data = ratingService.getUserRatings(userId, page, size);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取指定用户评分列表（仅管理员）
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getAdminUserRatings(@PathVariable Integer userId,
                                                         @RequestParam(defaultValue = "1") Integer page,
                                                         @RequestParam(defaultValue = "10") Integer size,
                                                         HttpServletRequest request) {
        try {
            Integer currentUserId = (Integer) request.getAttribute("currentUserId");
            if (currentUserId == null) {
                return Result.error("未登录");
            }
            // 检查是否为管理员
            Admin admin = adminMapper.selectById(currentUserId);
            if (admin == null) {
                return Result.error("无权限");
            }
            Map<String, Object> data = ratingService.getAdminUserRatings(userId, page, size);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除评分
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRating(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            ratingService.deleteRating(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class AddRatingRequest {
        private Integer foodId;
        private Integer score;

        public Integer getFoodId() {
            return foodId;
        }

        public void setFoodId(Integer foodId) {
            this.foodId = foodId;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }
    }
}

