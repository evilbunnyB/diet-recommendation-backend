package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论表 comment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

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
     * 评论内容
     */
    private String content;

    /**
     * 父评论ID，关联 comment.id（自关联）
     */
    private Integer parentId;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 用户名（联查 user 表返回，非 comment 表字段）
     */
    private String username;

    /**
     * 用户头像（联查 user 表返回，非 comment 表字段）
     */
    private String avatar;
}