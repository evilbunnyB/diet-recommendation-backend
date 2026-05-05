package cn.edu.hubu.foodrecommendationsystem.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RecommendMapper {

    /**
     * 用户行为条数：评分 + 收藏 + 点赞
     */
    @Select("SELECT " +
            "(SELECT COUNT(*) FROM rating WHERE user_id = #{userId}) + " +
            "(SELECT COUNT(*) FROM favorite WHERE user_id = #{userId}) + " +
            "(SELECT COUNT(*) FROM like_record WHERE user_id = #{userId})")
    Integer countUserBehaviors(@Param("userId") Integer userId);
}
