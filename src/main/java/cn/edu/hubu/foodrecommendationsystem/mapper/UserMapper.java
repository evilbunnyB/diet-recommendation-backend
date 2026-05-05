package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO user(username, password, nickname, phone, avatar, gender, birthday, role, status, created_time) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{phone}, #{avatar}, #{gender}, #{birthday}, " +
            "#{role}, #{status}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE user SET username = #{username}, password = #{password}, nickname = #{nickname}, " +
            "phone = #{phone}, avatar = #{avatar}, gender = #{gender}, birthday = #{birthday}, " +
            "role = #{role}, status = #{status}, created_time = #{createdTime} " +
            "WHERE id = #{id}")
    int update(User user);

    @Select("SELECT id, username, password, nickname, phone, avatar, gender, birthday, role, status, created_time " +
            "FROM user WHERE id = #{id}")
    User selectById(Integer id);

    @Select("SELECT id, username, password, nickname, phone, avatar, gender, birthday, role, status, created_time " +
            "FROM user")
    List<User> selectAll();

    // 后面用户模块中会用到：根据用户名查询
    @Select("SELECT id, username, password, nickname, phone, avatar, gender, birthday, role, status, created_time " +
            "FROM user WHERE username = #{username}")
    User selectByUsername(String username);

    @Update("UPDATE user SET avatar = #{avatarUrl} WHERE id = #{userId}")
    int updateAvatar(@Param("userId") Integer userId, @Param("avatarUrl") String avatarUrl);

    @Select("<script>" +
            "SELECT id, username, nickname, phone, avatar, status, created_time " +
            "FROM user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            " ORDER BY created_time DESC LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<User> selectPage(@Param("offset") Integer offset,
                          @Param("pageSize") Integer pageSize,
                          @Param("keyword") String keyword);

    @Select("<script>" +
            "SELECT COUNT(1) FROM user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            "</script>")
    Long count(@Param("keyword") String keyword);

    @Update("UPDATE user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM user")
    Long countAll();
}