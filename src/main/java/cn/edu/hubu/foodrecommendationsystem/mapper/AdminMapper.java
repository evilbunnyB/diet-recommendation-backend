package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminMapper {

    @Select("SELECT id, username, password, nickname, created_time FROM admin WHERE username = #{username}")
    Admin findByUsername(String username);

    @Select("SELECT id, username, password, nickname, created_time FROM admin WHERE id = #{id}")
    Admin selectById(Integer id);
}
