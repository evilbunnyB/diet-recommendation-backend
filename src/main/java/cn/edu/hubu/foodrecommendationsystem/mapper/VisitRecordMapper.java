package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.VisitRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface VisitRecordMapper {

    @Insert("INSERT INTO visit_record(user_id, ip, page_path, visit_time) " +
            "VALUES(#{userId}, #{ip}, #{pagePath}, #{visitTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(VisitRecord visitRecord);

    @Select("<script>" +
            "SELECT DATE_FORMAT(visit_time, '%m-%d') as date, COUNT(*) as count " +
            "FROM visit_record " +
            "WHERE visit_time >= #{startDate} " +
            "GROUP BY date " +
            "ORDER BY date ASC" +
            "</script>")
    List<Map<String, Object>> selectVisitTrend(@Param("startDate") LocalDateTime startDate);

    @Select("SELECT COUNT(*) FROM visit_record")
    Long countAll();
}
