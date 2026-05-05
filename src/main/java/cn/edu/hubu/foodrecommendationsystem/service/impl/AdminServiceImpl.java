package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import cn.edu.hubu.foodrecommendationsystem.mapper.AdminMapper;
import cn.edu.hubu.foodrecommendationsystem.service.AdminService;
import cn.edu.hubu.foodrecommendationsystem.util.JwtUtil;
import cn.edu.hubu.foodrecommendationsystem.util.Md5Util;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private AdminMapper adminMapper;

    @Override
    public String login(String username, String rawPassword) {
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new RuntimeException("用户名或密码不能为空");
        }
        Admin admin = adminMapper.findByUsername(username.trim());
        if (admin == null) {
            throw new RuntimeException("管理员用户名或密码错误");
        }
        String encrypted = Md5Util.md5(rawPassword);
        if (!encrypted.equals(admin.getPassword())) {
            throw new RuntimeException("管理员用户名或密码错误");
        }
        return JwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");
    }
}
