package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 浏览历史表 browse_history
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrowseHistory {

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
     * 浏览时间
     */
    private LocalDateTime browseTime;
}