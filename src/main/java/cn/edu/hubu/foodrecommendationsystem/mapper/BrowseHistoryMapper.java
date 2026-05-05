package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.BrowseHistory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BrowseHistoryMapper {

    @Insert("INSERT INTO browse_history(user_id, food_id, browse_time) " +
            "VALUES(#{userId}, #{foodId}, #{browseTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BrowseHistory browseHistory);

    @Delete("DELETE FROM browse_history WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE browse_history SET user_id = #{userId}, food_id = #{foodId}, browse_time = #{browseTime} " +
            "WHERE id = #{id}")
    int update(BrowseHistory browseHistory);

    @Select("SELECT id, user_id, food_id, browse_time FROM browse_history WHERE id = #{id}")
    BrowseHistory selectById(Integer id);

    @Select("SELECT id, user_id, food_id, browse_time FROM browse_history")
    List<BrowseHistory> selectAll();
}