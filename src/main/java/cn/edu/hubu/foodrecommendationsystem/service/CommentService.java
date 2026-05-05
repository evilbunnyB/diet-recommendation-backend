package cn.edu.hubu.foodrecommendationsystem.service;

import cn.edu.hubu.foodrecommendationsystem.entity.Comment;

import java.util.Map;

public interface CommentService {

    /**
     * 用户对美食发表评论（顶级评论，parentId 为空）
     */
    Comment add(Integer foodId, String content, Integer currentUserId);

    /**
     * 用户删除自己的评论
     */
    void delete(Integer commentId, Integer currentUserId);

    /**
     * 查询某道菜的所有评论（分页）
     */
    Map<String, Object> list(Integer foodId, Integer page, Integer pageSize);

    /**
     * 获取用户评论列表（分页）
     */
    Map<String, Object> getUserComments(Integer userId, Integer page, Integer pageSize);
}
