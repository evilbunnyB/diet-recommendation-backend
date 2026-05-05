package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO comment(user_id, food_id, content, parent_id, like_count, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{content}, #{parentId}, #{likeCount}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE comment SET user_id = #{userId}, food_id = #{foodId}, content = #{content}, " +
            "parent_id = #{parentId}, like_count = #{likeCount}, created_time = #{createdTime} " +
            "WHERE id = #{id}")
    int update(Comment comment);

    @Select("SELECT id, user_id, food_id, content, parent_id, like_count, created_time " +
            "FROM comment WHERE id = #{id}")
    Comment selectById(Integer id);

    @Select("SELECT id, user_id, food_id, content, parent_id, like_count, created_time FROM comment")
    List<Comment> selectAll();

    @Select("SELECT " +
            "c.id, c.user_id, c.food_id, c.content, c.parent_id, c.like_count, c.created_time, " +
            "u.username, u.avatar " +
            "FROM comment c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.food_id = #{foodId} " +
            "ORDER BY c.created_time DESC LIMIT #{offset}, #{pageSize}")
    List<Comment> selectPageByFoodId(@Param("foodId") Integer foodId,
                                     @Param("offset") Integer offset,
                                     @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(1) FROM comment WHERE food_id = #{foodId}")
    Long countByFoodId(@Param("foodId") Integer foodId);

    @Select("SELECT COUNT(*) FROM comment")
    Long countAll();

    @Select("<script>" +
            "SELECT " +
            "c.id as commentId, " +
            "c.food_id as foodId, " +
            "f.name as foodName, " +
            "f.image_url as foodImage, " +
            "f.category, " +
            "c.content, " +
            "c.created_time as createdTime " +
            "FROM comment c " +
            "JOIN food f ON c.food_id = f.id " +
            "WHERE c.user_id = #{userId} " +
            "ORDER BY c.created_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Map<String, Object>> selectUserCommentsPage(@Param("userId") Integer userId,
                                                    @Param("offset") Integer offset,
                                                    @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(*) FROM comment WHERE user_id = #{userId}")
    Long countUserComments(@Param("userId") Integer userId);
}