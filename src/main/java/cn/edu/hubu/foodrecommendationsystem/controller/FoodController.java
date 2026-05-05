package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.entity.User;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.UserMapper;
import cn.edu.hubu.foodrecommendationsystem.service.FoodService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/food")
public class FoodController {

    @Resource
    private FoodService foodService;

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 分页查询美食（支持分类、标签、上传者类型、排序、审核状态筛选）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) String tag,
                                            @RequestParam(required = false) String uploaderType,
                                            @RequestParam(required = false) String sort,
                                            @RequestParam(required = false) String status,
                                            HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            Map<String, Object> data = foodService.list(page, pageSize, keyword, category, tag, uploaderType, sort, status, userId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 当前登录用户上传的美食（分页，需登录）
     */
    @GetMapping("/user")
    public Result<Map<String, Object>> myUploads(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) String status,
                                                 HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            Map<String, Object> data = foodService.getByUserId(userId, page, pageSize, status);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取指定用户上传的美食列表（仅管理员）
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserUploads(@PathVariable Integer userId,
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
            Map<String, Object> data = foodService.getByUserId(userId, page, size, null);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据 ID 查询美食详情
     */
    @GetMapping("/{id}")
    public Result<Food> detail(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            Food food = foodService.getById(id, userId);
            return Result.success(food);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户上传美食（需登录）
     */
    @PostMapping
    public Result<Food> upload(HttpServletRequest request, @RequestBody Food food) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            
            // 判断是否是管理员
            if (isAdmin(userId)) {
                food.setUserId(0);      // 官方美食
                food.setStatus("approved");
            } else {
                food.setUserId(userId);
                food.setStatus("pending");
            }
            
            food.setCreatedTime(LocalDateTime.now());
            foodService.upload(food, userId);
            return Result.success(food);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 判断用户是否是管理员
     */
    private boolean isAdmin(Integer userId) {
        if (userId == null) return false;

        // 1. 查 user 表
        User user = userMapper.selectById(userId);
        if (user != null && "admin".equals(user.getRole())) {
            return true;
        }

        // 2. 查 admin 表（需要在 Controller 中注入 AdminMapper）
        Admin admin = adminMapper.selectById(userId);
        return admin != null;
    }

    /**
     * 修改美食（管理员可修改任何美食，用户只能修改自己驳回的美食）
     */
    @PutMapping("/{id}")
    public Result<Food> update(@PathVariable Integer id,
                               HttpServletRequest request,
                               @RequestBody Food food) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            Food updated = foodService.updateFood(id, food, userId);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员删除美食
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            foodService.adminDelete(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员审核通过
     */
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            foodService.approve(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员审核驳回
     */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Integer id,
                               @RequestBody(required = false) RejectRequest rejectRequest,
                               HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            String rejectReason = rejectRequest == null ? null : rejectRequest.getRejectReason();
            foodService.reject(id, rejectReason, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class RejectRequest {
        private String rejectReason;

        public String getRejectReason() {
            return rejectReason;
        }

        public void setRejectReason(String rejectReason) {
            this.rejectReason = rejectReason;
        }
    }
}
