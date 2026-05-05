package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.common.TagPresetData;
import cn.edu.hubu.foodrecommendationsystem.entity.UserTag;
import cn.edu.hubu.foodrecommendationsystem.mapper.UserTagMapper;
import cn.edu.hubu.foodrecommendationsystem.service.TagService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class TagServiceImpl implements TagService {

    private static final Set<String> ALLOWED_TYPES = new HashSet<>(
            Arrays.asList("cuisine", "taste", "taboo"));

    @Resource
    private UserTagMapper userTagMapper;

    @Override
    public UserTag add(String tagName, String tagType, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new RuntimeException("标签名称不能为空");
        }
        if (tagType == null || tagType.trim().isEmpty()) {
            throw new RuntimeException("标签类型不能为空");
        }

        String type = tagType.trim().toLowerCase();
        if (!ALLOWED_TYPES.contains(type)) {
            throw new RuntimeException("标签类型仅支持：cuisine、taste、taboo");
        }

        String name = tagName.trim();
        int dup = userTagMapper.countByUserAndTypeAndName(currentUserId, type, name);
        if (dup > 0) {
            throw new RuntimeException("该标签已存在");
        }

        UserTag userTag = new UserTag();
        userTag.setUserId(currentUserId);
        userTag.setTagType(type);
        userTag.setTagName(name);
        userTagMapper.insert(userTag);
        // insert 后主键回填到 userTag；若再查库需开启 map-underscore-to-camel-case，否则字段映射为 null
        if (userTag.getId() != null) {
            UserTag fromDb = userTagMapper.selectById(userTag.getId());
            if (fromDb != null) {
                return fromDb;
            }
        }
        return userTag;
    }

    @Override
    public void delete(Integer tagId, Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        if (tagId == null) {
            throw new RuntimeException("标签ID不能为空");
        }

        UserTag existing = userTagMapper.selectById(tagId);
        if (existing == null) {
            throw new RuntimeException("标签不存在");
        }
        if (!currentUserId.equals(existing.getUserId())) {
            throw new RuntimeException("只能删除自己的标签");
        }

        int deleted = userTagMapper.deleteByIdAndUserId(tagId, currentUserId);
        if (deleted <= 0) {
            throw new RuntimeException("删除失败");
        }
    }

    @Override
    public List<UserTag> list(Integer currentUserId) {
        if (currentUserId == null) {
            throw new RuntimeException("未登录");
        }
        return userTagMapper.selectByUserId(currentUserId);
    }

    @Override
    public Map<String, List<String>> preset() {
        return TagPresetData.preset();
    }
}
