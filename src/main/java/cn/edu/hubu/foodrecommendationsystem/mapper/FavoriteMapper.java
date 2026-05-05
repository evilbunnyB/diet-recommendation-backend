package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.entity.Favorite;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Insert("INSERT INTO favorite(user_id, food_id, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Favorite favorite);

    @Delete("DELETE FROM favorite WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE favorite SET user_id = #{userId}, food_id = #{foodId}, created_time = #{createdTime} " +
            "WHERE id = #{id}")
    int update(Favorite favorite);

    @Select("SELECT id, user_id, food_id, created_time FROM favorite WHERE id = #{id}")
    Favorite selectById(Integer id);

    @Select("SELECT id, user_id, food_id, created_time FROM favorite")
    List<Favorite> selectAll();

    @Insert("INSERT INTO favorite(user_id, food_id, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertFavorite(@Param("userId") Integer userId,
                        @Param("foodId") Integer foodId,
                        @Param("createdTime") java.time.LocalDateTime createdTime);

    @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND food_id = #{foodId}")
    int deleteByUserIdAndFoodId(@Param("userId") Integer userId,
                                   @Param("foodId") Integer foodId);

    @Select("SELECT COUNT(1) FROM favorite WHERE user_id = #{userId} AND food_id = #{foodId}")
    int countByUserIdAndFoodId(@Param("userId") Integer userId,
                                 @Param("foodId") Integer foodId);

    @Select("<script>" +
            "SELECT " +
            "food.id, food.name, food.user_id, food.category, food.tags, food.image_url, " +
            "food.description, food.ingredients, food.steps, food.tips, food.creator_score, " +
            "food.status, food.reject_reason, food.created_time " +
            "FROM favorite " +
            "JOIN food ON favorite.food_id = food.id " +
            "WHERE favorite.user_id = #{userId} AND food.status = 'approved' " +
            "ORDER BY favorite.created_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Food> selectFavoriteFoodsByUserId(@Param("userId") Integer userId,
                                            @Param("offset") Integer offset,
                                            @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(1) FROM favorite " +
            "JOIN food ON favorite.food_id = food.id " +
            "WHERE favorite.user_id = #{userId} AND food.status = 'approved'")
    Long countFavoriteFoodsByUserId(@Param("userId") Integer userId);

    @Select("SELECT food_id FROM favorite WHERE user_id = #{userId}")
    List<Integer> selectFoodIdsByUserId(@Param("userId") Integer userId);
}