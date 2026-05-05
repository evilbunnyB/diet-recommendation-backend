package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Comment;
import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.mapper.CommentMapper;
import cn.edu.hubu.foodrecommendationsystem.mapper.FoodMapper;
import cn.edu.hubu.foodrecommendationsystem.service.CommentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private FoodMapper foodMapper;

    @Override
    public Comment add(Integer foodId, String content, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }

        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new RuntimeException("美食不存在");
        }
        if (!"approved".equalsIgnoreCase(food.getStatus())) {
            throw new RuntimeException("该美食尚未通过审核，无法评论");
        }

        Comment comment = new Comment();
        comment.setUserId(currentUserId);
        comment.setFoodId(foodId);
        comment.setContent(content.trim());
        comment.setParentId(null);
        comment.setLikeCount(0);
        comment.setCreatedTime(LocalDateTime.now());

        commentMapper.insert(comment);
        return commentMapper.selectById(comment.getId());
    }

    @Override
    public void delete(Integer commentId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (commentId == null) {
            throw new RuntimeException("评论ID不能为空");
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!currentUserId.equals(comment.getUserId())) {
            throw new RuntimeException("只能删除自己的评论");
        }

        int deleted = commentMapper.deleteById(commentId);
        if (deleted <= 0) {
            throw new RuntimeException("删除失败");
        }
    }

    @Override
    public Map<String, Object> list(Integer foodId, Integer page, Integer pageSize) {
        if (foodId == null) {
            throw new RuntimeException("foodId不能为空");
        }

        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;

        List<Comment> records = commentMapper.selectPageByFoodId(foodId, offset, size);
        Long total = commentMapper.countByFoodId(foodId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        result.put("page", currentPage);
        result.put("pageSize", size);
        return result;
    }

    @Override
    public Map<String, Object> getUserComments(Integer userId, Integer page, Integer pageSize) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }

        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (currentPage - 1) * size;

        List<Map<String, Object>> records = commentMapper.selectUserCommentsPage(userId, offset, size);
        Long total = commentMapper.countUserComments(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", total == null ? 0L : total);
        return result;
    }
}
