package cn.edu.hubu.foodrecommendationsystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 美食表 food
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Food {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 美食名称
     */
    private String name;

    /**
     * 上传用户ID，关联 user.id
     */
    private Integer userId;

    /**
     * 分类
     */
    private String category;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 描述
     */
    private String description;

    /**
     * 食材
     */
    private String ingredients;

    /**
     * 步骤
     */
    private String steps;

    /**
     * 小贴士
     */
    private String tips;

    /**
     * 上传者自评分
     */
    private Integer creatorScore;

    /**
     * 审核状态（如：pending/approved/rejected）
     */
    private String status;

    /**
     * 审核驳回原因
     */
    private String rejectReason;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 平均评分（由 rating 表聚合计算）
     */
    private Double rating;

    /**
     * 收藏数（由 favorite 表统计）
     */
    private Long favoriteCount;

    /**
     * 当前用户是否已收藏（由 favorite 表计算）
     */
    private Boolean isFavorite;

    /**
     * 评论数（由 comment 表统计）
     */
    private Long commentCount;

    /**
     * 上传者昵称（由 SQL 联查计算，非数据库字段）
     */
    private String uploader;
}