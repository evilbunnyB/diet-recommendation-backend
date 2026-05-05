package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @Resource
    private AdminMapper adminMapper;

    /**
     * 用户收藏美食
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody AddFavoriteRequest requestBody,
                              HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Integer foodId = requestBody == null ? null : requestBody.getFoodId();
            favoriteService.addFavorite(foodId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户取消收藏
     */
    @DeleteMapping("/remove/{foodId}")
    public Result<Void> remove(@PathVariable Integer foodId,
                                 HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            favoriteService.removeFavorite(foodId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询当前用户收藏列表（分页）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Map<String, Object> data = favoriteService.list(page, pageSize, userId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查某道菜是否已被当前用户收藏
     */
    @GetMapping("/check/{foodId}")
    public Result<Boolean> check(@PathVariable Integer foodId,
                                  HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            boolean checked = favoriteService.check(foodId, userId);
            return Result.success(checked);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取指定用户收藏列表（仅管理员）
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserFavorites(@PathVariable Integer userId,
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
            Map<String, Object> data = favoriteService.list(page, size, userId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class AddFavoriteRequest {
        private Integer foodId;

        public Integer getFoodId() {
            return foodId;
        }

        public void setFoodId(Integer foodId) {
            this.foodId = foodId;
        }
    }
}

