package cn.edu.hubu.foodrecommendationsystem.service;

import cn.edu.hubu.foodrecommendationsystem.entity.User;

import java.util.Map;

public interface UserService {

    /**
     * 用户注册（内部完成用户名唯一性校验、密码MD5加密）
     */
    User register(User user);

    /**
     * 用户登录，校验密码成功后返回JWT token
     */
    String login(String username, String rawPassword);

    /**
     * 个人信息修改（不处理密码），根据 userId 更新基础资料
     */
    User updateProfile(Integer userId, User profileInfo);

    /**
     * 根据ID查询用户
     */
    User getById(Integer id);

    void updateAvatar(Integer userId, String avatarUrl);

    /**
     * 管理员：分页查询用户（不含密码）
     */
    Map<String, Object> adminList(Integer page, Integer pageSize, String keyword);

    /**
     * 管理员：更新用户状态 active / disabled
     */
    void updateStatus(Integer id, String status);

    /**
     * 管理员：获取用户详情（包含驳回数量）
     */
    Map<String, Object> getUserDetail(Integer userId);
}