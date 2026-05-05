package cn.edu.hubu.foodrecommendationsystem.service;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;

import java.util.Map;

public interface FoodService {

    /**
     * 分页查询美食（支持分类、标签、上传者类型筛选）
     */
    Map<String, Object> list(Integer page,
                             Integer pageSize,
                             String keyword,
                             String category,
                             String tag,
                             String uploaderType,
                             String sort,
                             String status,
                             Integer currentUserId);

    /**
     * 根据ID查询美食详情
     */
    Food getById(Integer id, Integer currentUserId);

    /**
     * 用户上传美食，状态默认 pending
     */
    Food upload(Food food, Integer currentUserId);

    /**
     * 管理员修改美食
     */
    Food adminUpdate(Integer id, Food food, Integer currentUserId);

    /**
     * 修改美食（支持用户修改自己驳回的美食）
     */
    Food updateFood(Integer id, Food food, Integer currentUserId);

    /**
     * 管理员删除美食
     */
    void adminDelete(Integer id, Integer currentUserId);

    /**
     * 管理员审核通过
     */
    void approve(Integer id, Integer currentUserId);

    /**
     * 管理员审核驳回
     */
    void reject(Integer id, String rejectReason, Integer currentUserId);

    /**
     * 获取当前用户上传的美食（分页）
     */
    Map<String, Object> getByUserId(Integer userId, Integer page, Integer pageSize, String status);
}
