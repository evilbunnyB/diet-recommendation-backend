package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.CommentMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.UserMapper;
import cn.edu.hubu.foodrecommendationsystem.service.AdminService;
import cn.edu.hubu.foodrecommendationsystem.service.UserService;
import cn.edu.hubu.foodrecommendationsystem.service.VisitRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private UserService userService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FoodMapper foodMapper;

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private VisitRecordService visitRecordService;

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        try {
            String token = adminService.login(request == null ? null : request.getUsername(),
                    request == null ? null : request.getPassword());
            return Result.success(token);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/users")
    public Result<Map<String, Object>> listUsers(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                                   @RequestParam(required = false) String keyword,
                                                   HttpServletRequest request) {
        try {
            Integer adminId = (Integer) request.getAttribute("currentUserId");
            if (!isAdmin(adminId)) {
                return Result.error("无权限");
            }
            Map<String, Object> data = userService.adminList(page, pageSize, keyword);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Integer id,
                                         @RequestBody Map<String, String> body,
                                         HttpServletRequest request) {
        try {
            Integer adminId = (Integer) request.getAttribute("currentUserId");
            if (!isAdmin(adminId)) {
                return Result.error("无权限");
            }
            String status = body == null ? null : body.get("status");
            userService.updateStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户基本信息（仅管理员）
     */
    @GetMapping("/users/{userId}")
    public Result<Map<String, Object>> getUserDetail(@PathVariable Integer userId, HttpServletRequest request) {
        try {
            Integer adminId = (Integer) request.getAttribute("currentUserId");
            if (!isAdmin(adminId)) {
                return Result.error("无权限");
            }
            Map<String, Object> data = userService.getUserDetail(userId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private boolean isAdmin(Integer adminId) {
        if (adminId == null) {
            return false;
        }
        Admin admin = adminMapper.selectById(adminId);
        return admin != null;
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }


    }
    /**
     * 数据看板统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(HttpServletRequest request) {
        try {
            Integer adminId = (Integer) request.getAttribute("currentUserId");
            if (!isAdmin(adminId)) {
                return Result.error("无权限");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("userCount", userMapper.countAll());
            data.put("foodCount", foodMapper.countAllNotRejected());
            data.put("approvedCount", foodMapper.countApproved());
            data.put("pendingCount", foodMapper.countPending());
            data.put("commentCount", commentMapper.countAll());
            data.put("visitCount", visitRecordService.getTotalVisits());

            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 访问量趋势
     */
    @GetMapping("/visits")
    public Result<Map<String, Object>> visits(@RequestParam(defaultValue = "7") Integer days, HttpServletRequest request) {
        try {
            Integer adminId = (Integer) request.getAttribute("currentUserId");
            if (!isAdmin(adminId)) {
                return Result.error("无权限");
            }
            Map<String, Object> data = visitRecordService.getVisitTrend(days);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
