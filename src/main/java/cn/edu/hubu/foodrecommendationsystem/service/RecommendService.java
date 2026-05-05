package cn.edu.hubu.foodrecommendationsystem.service;

import java.util.Map;

public interface RecommendService {

    /**
     * 个性化推荐：冷启动（行为少于 5 条）按兴趣标签；否则协同过滤（余弦相似度 + TopK 邻居）
     *
     * @return data 含 list、total、page、pageSize
     */
    Map<String, Object> recommend(Integer userId, Integer page, Integer pageSize);
}
