package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.entity.UserTag;
import cn.edu.hubu.foodrecommendationsystem.service.TagService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tag")
public class TagController {

    @Resource
    private TagService tagService;

    /**
     * 用户添加兴趣标签
     */
    @PostMapping("/add")
    public Result<UserTag> add(@RequestBody AddTagRequest requestBody,
                               HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            String tagName = requestBody == null ? null : requestBody.getTagName();
            String tagType = requestBody == null ? null : requestBody.getTagType();
            UserTag created = tagService.add(tagName, tagType, userId);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户删除自己的标签
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            tagService.delete(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询当前用户的标签列表
     */
    @GetMapping("/list")
    public Result<List<UserTag>> list(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("currentUserId");
            if (userId == null) {
                return Result.error("未登录");
            }
            List<UserTag> tags = tagService.list(userId);
            return Result.success(tags);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 预设标签列表（公开）
     */
    @GetMapping("/preset")
    public Result<Map<String, List<String>>> preset() {
        try {
            Map<String, List<String>> data = tagService.preset();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class AddTagRequest {
        private String tagName;
        private String tagType;

        public String getTagName() {
            return tagName;
        }

        public void setTagName(String tagName) {
            this.tagName = tagName;
        }

        public String getTagType() {
            return tagType;
        }

        public void setTagType(String tagType) {
            this.tagType = tagType;
        }
    }
}
