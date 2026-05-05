package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户表 user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 用户名（唯一）
     */
    private String username;

    /**
     * 登录密码（MD5加密后存储）
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 性别
     */
    private String gender;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 角色（user/admin）
     */
    private String role;

    /**
     * 状态（active/disabled 等）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}