package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 收藏表 favorite
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {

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
     * 创建时间
     */
    private LocalDateTime createdTime;
}