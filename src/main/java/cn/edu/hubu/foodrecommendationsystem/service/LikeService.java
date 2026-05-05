package cn.edu.hubu.foodrecommendationsystem.service;

public interface LikeService {

    /**
     * 用户点赞美食
     */
    void add(Integer foodId, Integer currentUserId);

    /**
     * 用户取消点赞
     */
    void remove(Integer foodId, Integer currentUserId);

    /**
     * 查询某道菜的点赞数
     */
    Long count(Integer foodId);

    /**
     * 查询当前用户是否点赞了某道菜
     */
    boolean check(Integer foodId, Integer currentUserId);
}
