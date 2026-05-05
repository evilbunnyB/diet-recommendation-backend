package cn.edu.hubu.foodrecommendationsystem.service;

import cn.edu.hubu.foodrecommendationsystem.entity.UserTag;

import java.util.List;
import java.util.Map;

public interface TagService {

    /**
     * 用户添加兴趣标签
     */
    UserTag add(String tagName, String tagType, Integer currentUserId);

    /**
     * 用户删除自己的标签
     */
    void delete(Integer tagId, Integer currentUserId);

    /**
     * 查询当前用户的标签列表
     */
    List<UserTag> list(Integer currentUserId);

    /**
     * 预设标签列表（按 tagType 分组）
     */
    Map<String, List<String>> preset();
}
