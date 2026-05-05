package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.service.LikeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    @Resource
    private LikeService likeService;

    /**
     * 用户点赞美食
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody AddLikeRequest requestBody,
                            HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Integer foodId = requestBody == null ? null : requestBody.getFoodId();
            likeService.add(foodId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户取消点赞
     */
    @DeleteMapping("/remove/{foodId}")
    public Result<Void> remove(@PathVariable Integer foodId,
                               HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            likeService.remove(foodId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询某道菜的点赞数（公开）
     */
    @GetMapping("/count/{foodId}")
    public Result<Long> count(@PathVariable Integer foodId) {
        try {
            Long total = likeService.count(foodId);
            return Result.success(total);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询当前用户是否点赞了某道菜
     */
    @GetMapping("/check/{foodId}")
    public Result<Boolean> check(@PathVariable Integer foodId,
                                 HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            boolean liked = likeService.check(foodId, userId);
            return Result.success(liked);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class AddLikeRequest {
        private Integer foodId;

        public Integer getFoodId() {
            return foodId;
        }

        public void setFoodId(Integer foodId) {
            this.foodId = foodId;
        }
    }
}
