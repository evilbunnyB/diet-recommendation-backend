package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 点赞记录表 like_record
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikeRecord {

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
     * 点赞时间
     */
    private LocalDateTime createdTime;
}