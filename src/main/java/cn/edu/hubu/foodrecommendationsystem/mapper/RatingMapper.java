package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.Rating;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface RatingMapper {

    @Insert("INSERT INTO rating(user_id, food_id, score, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{score}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Rating rating);

    @Delete("DELETE FROM rating WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE rating SET user_id = #{userId}, food_id = #{foodId}, score = #{score}, " +
            "created_time = #{createdTime} WHERE id = #{id}")
    int update(Rating rating);

    @Select("SELECT id, user_id, food_id, score, created_time FROM rating WHERE id = #{id}")
    Rating selectById(Integer id);

    @Select("SELECT id, user_id, food_id, score, created_time FROM rating")
    List<Rating> selectAll();

    @Insert("INSERT INTO rating(user_id, food_id, score, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{score}, #{createdTime}) " +
            "ON DUPLICATE KEY UPDATE score = VALUES(score), created_time = VALUES(created_time)")
    int insertOrUpdate(@Param("userId") Integer userId,
                       @Param("foodId") Integer foodId,
                       @Param("score") Integer score,
                       @Param("createdTime") java.time.LocalDateTime createdTime);

    @Select("SELECT id, user_id, food_id, score, created_time " +
            "FROM rating WHERE user_id = #{userId} AND food_id = #{foodId} LIMIT 1")
    Rating selectByUserIdAndFoodId(@Param("userId") Integer userId,
                                   @Param("foodId") Integer foodId);

    @Select("SELECT AVG(score) FROM rating WHERE food_id = #{foodId}")
    Double avgScoreByFoodId(@Param("foodId") Integer foodId);

    @Select("SELECT food_id FROM rating WHERE user_id = #{userId}")
    List<Integer> selectFoodIdsByUserId(@Param("userId") Integer userId);

    @Select("<script>" +
            "SELECT " +
            "r.id as ratingId, " +
            "r.food_id as foodId, " +
            "r.score, " +
            "r.created_time as createdTime, " +
            "f.name as foodName, " +
            "f.category, " +
            "f.image_url as foodImage " +
            "FROM rating r " +
            "JOIN food f ON r.food_id = f.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.created_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Map<String, Object>> selectUserRatingsPage(@Param("userId") Integer userId,
                                                  @Param("offset") Integer offset,
                                                  @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(*) FROM rating WHERE user_id = #{userId}")
    Long countUserRatings(@Param("userId") Integer userId);
}