package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户标签表 user_tag
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserTag {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 用户ID，关联 user.id
     */
    private Integer userId;

    /**
     * 标签类型（如：口味/菜系/场景等）
     */
    private String tagType;

    /**
     * 标签名称
     */
    private String tagName;
}