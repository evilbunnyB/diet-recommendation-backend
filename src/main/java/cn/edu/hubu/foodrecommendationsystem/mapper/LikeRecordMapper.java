package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.LikeRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LikeRecordMapper {

    @Insert("INSERT INTO like_record(user_id, food_id, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LikeRecord likeRecord);

    @Delete("DELETE FROM like_record WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE like_record SET user_id = #{userId}, food_id = #{foodId}, created_time = #{createdTime} " +
            "WHERE id = #{id}")
    int update(LikeRecord likeRecord);

    @Select("SELECT id, user_id, food_id, created_time FROM like_record WHERE id = #{id}")
    LikeRecord selectById(Integer id);

    @Select("SELECT id, user_id, food_id, created_time FROM like_record")
    List<LikeRecord> selectAll();

    @Insert("INSERT INTO like_record(user_id, food_id, created_time) " +
            "VALUES(#{userId}, #{foodId}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertLike(@Param("userId") Integer userId,
                   @Param("foodId") Integer foodId,
                   @Param("createdTime") java.time.LocalDateTime createdTime);

    @Delete("DELETE FROM like_record WHERE user_id = #{userId} AND food_id = #{foodId}")
    int deleteByUserIdAndFoodId(@Param("userId") Integer userId,
                                @Param("foodId") Integer foodId);

    @Select("SELECT COUNT(1) FROM like_record WHERE user_id = #{userId} AND food_id = #{foodId}")
    int countByUserIdAndFoodId(@Param("userId") Integer userId,
                               @Param("foodId") Integer foodId);

    @Select("SELECT COUNT(1) FROM like_record WHERE food_id = #{foodId}")
    Long countByFoodId(@Param("foodId") Integer foodId);

    @Select("SELECT food_id FROM like_record WHERE user_id = #{userId}")
    List<Integer> selectFoodIdsByUserId(@Param("userId") Integer userId);
}