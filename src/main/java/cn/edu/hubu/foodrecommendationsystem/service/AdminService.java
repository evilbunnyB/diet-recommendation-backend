package cn.edu.hubu.foodrecommendationsystem.service;

public interface AdminService {

    /**
     * 管理员登录，成功返回 JWT token
     */
    String login(String username, String rawPassword);
}
