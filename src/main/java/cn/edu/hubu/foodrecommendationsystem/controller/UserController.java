package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.User;
import cn.edu.hubu.foodrecommendationsystem.service.UserService;
import cn.edu.hubu.foodrecommendationsystem.util.JwtUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;

@RestController
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/api/user/register")
    public Result<String> register(@RequestBody User user) {
        try {
            User created = userService.register(user);
            String token = JwtUtil.generateToken(created.getId(), created.getUsername());
            return Result.success(token);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 登录，返回 JWT token
     */
    @PostMapping("/api/user/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        try {
            String token = userService.login(request.getUsername(), request.getPassword());
            return Result.success(token);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 个人信息修改（依赖拦截器写入的当前用户）
     * 前端需在请求头中携带 Authorization: Bearer <token>
     */
    @PutMapping("/api/user/profile")
    public Result<User> updateProfile(HttpServletRequest request,
                                      @RequestBody User profileInfo) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            User updated = userService.updateProfile(userId, profileInfo);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/api/user/me")
    public Result<User> me(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            User user = userService.getById(userId);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/api/user/avatar")
    public Result<String> uploadAvatar(HttpServletRequest request,
                                       @RequestParam("file") MultipartFile file) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + suffix;

            String uploadPath = "D:/A-毕业设计/uploads/avatars/";
            File dest = new File(uploadPath + fileName);
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            file.transferTo(dest);

            String avatarUrl = "http://localhost:8081/uploads/avatars/" + fileName;
            userService.updateAvatar(userId, avatarUrl);

            return Result.success(avatarUrl);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 登录请求体
     */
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
}
