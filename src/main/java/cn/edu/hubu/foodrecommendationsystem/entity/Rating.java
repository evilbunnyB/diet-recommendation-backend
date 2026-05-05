package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评分表 rating
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 用户ID，关联 user.id
     */
    private Integer userId;

    /**
     * 美食ID，关联 food.id
     */
    private Integer foodId;

    /**
     * 评分（1-5）
     */
    private Integer score;

    /**
     * 评分时间
     */
    private LocalDateTime createdTime;
}