package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.UserTag;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserTagMapper {

    @Insert("INSERT INTO user_tag(user_id, tag_type, tag_name) " +
            "VALUES(#{userId}, #{tagType}, #{tagName})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(UserTag userTag);

    @Delete("DELETE FROM user_tag WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE user_tag SET user_id = #{userId}, tag_type = #{tagType}, tag_name = #{tagName} " +
            "WHERE id = #{id}")
    int update(UserTag userTag);

    @Select("SELECT id, user_id, tag_type, tag_name FROM user_tag WHERE id = #{id}")
    UserTag selectById(Integer id);

    @Select("SELECT id, user_id, tag_type, tag_name FROM user_tag")
    List<UserTag> selectAll();

    @Select("SELECT id, user_id, tag_type, tag_name FROM user_tag WHERE user_id = #{userId}")
    List<UserTag> selectByUserId(Integer userId);

    @Select("SELECT COUNT(1) FROM user_tag WHERE user_id = #{userId} AND tag_type = #{tagType} AND tag_name = #{tagName}")
    int countByUserAndTypeAndName(@Param("userId") Integer userId,
                                  @Param("tagType") String tagType,
                                  @Param("tagName") String tagName);

    @Delete("DELETE FROM user_tag WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);
}