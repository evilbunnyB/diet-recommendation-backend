package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.User;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.UserMapper;
import cn.edu.hubu.foodrecommendationsystem.service.UserService;
import cn.edu.hubu.foodrecommendationsystem.util.JwtUtil;
import cn.edu.hubu.foodrecommendationsystem.util.Md5Util;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private FoodMapper foodMapper;

    @Override
    public User register(User user) {
        // 用户名唯一性校验
        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (dbUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 密码MD5加密
        String encrypted = Md5Util.md5(user.getPassword());
        user.setPassword(encrypted);

        // 默认角色、状态、创建时间
        if (user.getRole() == null) {
            user.setRole("user");
        }
        if (user.getStatus() == null) {
            user.setStatus("active");
        }
        user.setCreatedTime(LocalDateTime.now());

        userMapper.insert(user);
        return userMapper.selectById(user.getId());
    }

    @Override
    public String login(String username, String rawPassword) {
        User dbUser = userMapper.selectByUsername(username);
        if (dbUser == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        String encrypted = Md5Util.md5(rawPassword);
        if (!encrypted.equals(dbUser.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!"active".equalsIgnoreCase(dbUser.getStatus())) {
            throw new RuntimeException("账号已被禁用");
        }
        return JwtUtil.generateToken(dbUser.getId(), dbUser.getUsername());
    }

    @Override
    public User updateProfile(Integer userId, User profileInfo) {
        User dbUser = userMapper.selectById(userId);
        if (dbUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 这里只更新基础资料，不修改用户名和密码
        if (profileInfo.getNickname() != null) {
            dbUser.setNickname(profileInfo.getNickname());
        }
        if (profileInfo.getPhone() != null) {
            dbUser.setPhone(profileInfo.getPhone());
        }
        if (profileInfo.getAvatar() != null) {
            dbUser.setAvatar(profileInfo.getAvatar());
        }
        if (profileInfo.getGender() != null) {
            dbUser.setGender(profileInfo.getGender());
        }
        if (profileInfo.getBirthday() != null) {
            dbUser.setBirthday(profileInfo.getBirthday());
        }

        userMapper.update(dbUser);
        return userMapper.selectById(userId);
    }

    @Override
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public void updateAvatar(Integer userId, String avatarUrl) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            throw new RuntimeException("头像地址不能为空");
        }
        User dbUser = userMapper.selectById(userId);
        if (dbUser == null) {
            throw new RuntimeException("用户不存在");
        }
        userMapper.updateAvatar(userId, avatarUrl);
    }

    @Override
    public Map<String, Object> adminList(Integer page, Integer pageSize, String keyword) {
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;
        String kw = keyword == null ? null : keyword.trim();
        if (kw != null && kw.isEmpty()) {
            kw = null;
        }
        List<User> list = userMapper.selectPage(offset, size, kw);
        for (User u : list) {
            u.setPassword(null);
        }
        Long total = userMapper.count(kw);
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total == null ? 0L : total);
        return data;
    }

    @Override
    public void updateStatus(Integer id, String status) {
        if (id == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new RuntimeException("状态不能为空");
        }
        String s = status.trim().toLowerCase();
        if (!"active".equals(s) && !"disabled".equals(s)) {
            throw new RuntimeException("状态仅支持 active 或 disabled");
        }
        User db = userMapper.selectById(id);
        if (db == null) {
            throw new RuntimeException("用户不存在");
        }
        int n = userMapper.updateStatus(id, s);
        if (n == 0) {
            throw new RuntimeException("更新失败");
        }
    }

    @Override
    public Map<String, Object> getUserDetail(Integer userId) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", user.getId());
        detail.put("username", user.getUsername());
        detail.put("nickname", user.getNickname());
        detail.put("phone", user.getPhone());
        detail.put("avatar", user.getAvatar());
        detail.put("status", user.getStatus());
        detail.put("createdTime", user.getCreatedTime());
        
        // 获取用户的驳回数量
        Long rejectedCount = foodMapper.countRejectedByUserId(userId);
        detail.put("rejectedCount", rejectedCount == null ? 0 : rejectedCount);
        
        return detail;
    }
}