package cn.edu.hubu.foodrecommendationsystem.service;

import java.util.Map;

public interface RatingService {

    /**
     * 用户对美食评分（1-5星），若已评过则更新
     */
    void addOrUpdate(Integer foodId, Integer score, Integer currentUserId);

    /**
     * 查询某道菜的平均分
     */
    Double avg(Integer foodId);

    /**
     * 查询当前用户对某道菜的评分
     */
    Integer myScore(Integer foodId, Integer currentUserId);

    /**
     * 获取用户评分列表（分页）
     */
    Map<String, Object> getUserRatings(Integer userId, Integer page, Integer pageSize);

    /**
     * 管理员获取指定用户评分列表（分页）
     */
    Map<String, Object> getAdminUserRatings(Integer targetUserId, Integer page, Integer pageSize);

    /**
     * 删除评分（只能删除自己的）
     */
    void deleteRating(Integer id, Integer currentUserId);
}

