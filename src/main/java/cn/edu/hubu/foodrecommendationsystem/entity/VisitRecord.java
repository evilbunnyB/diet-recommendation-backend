package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 访问记录表 visit_record
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitRecord {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 用户ID，关联 user.id
     */
    private Integer userId;

    /**
     * IP地址
     */
    private String ip;

    /**
     * 访问路径
     */
    private String pagePath;

    /**
     * 访问时间
     */
    private LocalDateTime visitTime;
}
