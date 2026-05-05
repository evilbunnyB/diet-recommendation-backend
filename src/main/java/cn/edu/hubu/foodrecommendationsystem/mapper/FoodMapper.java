package cn.edu.hubu.foodrecommendationsystem.mapper;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FoodMapper {

    @Insert("INSERT INTO food(name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time) " +
            "VALUES(#{name}, #{userId}, #{category}, #{tags}, #{imageUrl}, #{description}, #{ingredients}, " +
            "#{steps}, #{tips}, #{creatorScore}, #{status}, #{rejectReason}, #{createdTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Food food);

    @Delete("DELETE FROM food WHERE id = #{id}")
    int deleteById(Integer id);

    @Update("UPDATE food SET name = #{name}, user_id = #{userId}, category = #{category}, tags = #{tags}, " +
            "image_url = #{imageUrl}, description = #{description}, ingredients = #{ingredients}, " +
            "steps = #{steps}, tips = #{tips}, creator_score = #{creatorScore}, status = #{status}, " +
            "reject_reason = #{rejectReason}, created_time = #{createdTime} " +
            "WHERE id = #{id}")
    int update(Food food);

    @Select("SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time " +
            "FROM food WHERE id = #{id}")
    Food selectById(Integer id);

    @Select("SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = food.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = food.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = food.id) AS isFavorite " +
            "FROM food WHERE id = #{id}")
    Food selectByIdWithDetails(@Param("id") Integer id, @Param("userId") Integer userId);

    @Select("SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time FROM food")
    List<Food> selectAll();

    @Select("<script>" +
            "SELECT " +
            "f.id, f.name, f.user_id, f.category, f.tags, f.image_url, f.description, f.ingredients, f.steps, f.tips, " +
            "f.creator_score, f.status, f.reject_reason, f.created_time, " +
            "CASE " +
            "  WHEN f.user_id = 0 THEN '官方' " +
            "  WHEN u.nickname IS NULL THEN '已注销' " +
            "  ELSE u.nickname " +
            "END AS uploader, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = f.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = f.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = f.id) AS isFavorite " +
            "FROM food f " +
            "LEFT JOIN user u ON f.user_id = u.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> " +
            "AND (f.name LIKE CONCAT('%', #{keyword}, '%') OR f.tags LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'> AND f.category = #{category} </if>" +
            "<if test='tag != null and tag != \"\"'> AND f.tags LIKE CONCAT('%', #{tag}, '%') </if>" +
            "<if test='uploaderType == \"official\"'> AND (f.user_id IS NULL OR f.user_id = 0) </if>" +
            "<if test='uploaderType == \"user\"'> AND f.user_id IS NOT NULL AND f.user_id &gt; 0 </if>" +
            "<if test='status != null and status != \"\"'> AND f.status = #{status} </if>" +
            "<choose>" +
            "<when test='sort == \"rating\"'> ORDER BY rating DESC, f.created_time DESC </when>" +
            "<when test='sort == \"favorite\"'> ORDER BY favoriteCount DESC, f.created_time DESC </when>" +
            "<otherwise> ORDER BY f.created_time DESC </otherwise>" +
            "</choose>" +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Food> selectPage(@Param("offset") Integer offset,
                          @Param("pageSize") Integer pageSize,
                          @Param("keyword") String keyword,
                          @Param("category") String category,
                          @Param("tag") String tag,
                          @Param("uploaderType") String uploaderType,
                          @Param("status") String status,
                          @Param("sort") String sort,
                          @Param("userId") Integer userId);

    @Select("<script>" +
            "SELECT COUNT(1) FROM food WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> " +
            "AND (name LIKE CONCAT('%', #{keyword}, '%') OR tags LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'> AND category = #{category} </if>" +
            "<if test='tag != null and tag != \"\"'> AND tags LIKE CONCAT('%', #{tag}, '%') </if>" +
            "<if test='uploaderType == \"official\"'> AND (user_id IS NULL OR user_id = 0) </if>" +
            "<if test='uploaderType == \"user\"'> AND user_id IS NOT NULL AND user_id &gt; 0 </if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status} </if>" +
            "</script>")
    Long count(@Param("keyword") String keyword,
               @Param("category") String category,
               @Param("tag") String tag,
               @Param("uploaderType") String uploaderType,
               @Param("status") String status);

    @Update("UPDATE food SET status = #{status}, reject_reason = #{rejectReason} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id,
                     @Param("status") String status,
                     @Param("rejectReason") String rejectReason);

    /**
     * 冷启动：按兴趣标签模糊匹配 food.tags（已审核通过）
     */
    @Select("SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = food.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = food.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = food.id) AS isFavorite " +
            "FROM food WHERE status = 'approved' AND tags IS NOT NULL AND tags LIKE CONCAT('%', #{tag}, '%') " +
            "ORDER BY created_time DESC")
    List<Food> selectApprovedByTagLike(@Param("tag") String tag, @Param("userId") Integer userId);

    @Select("<script>" +
            "SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = food.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = food.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = food.id) AS isFavorite " +
            "FROM food WHERE status = 'approved' AND (category = #{tag} OR tags LIKE CONCAT('%', #{tag}, '%')) " +
            "ORDER BY created_time DESC" +
            "</script>")
    List<Food> selectApprovedByTagOrCategory(@Param("tag") String tag, @Param("userId") Integer userId);

    @Select("SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = food.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = food.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = food.id) AS isFavorite " +
            "FROM food WHERE status = 'approved' ORDER BY created_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<Food> selectApprovedPage(@Param("offset") Integer offset,
                                  @Param("pageSize") Integer pageSize,
                                  @Param("userId") Integer userId);

    @Select("SELECT COUNT(1) FROM food WHERE status = 'approved'")
    Long countApproved();

    @Select("<script>" +
            "SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time, " +
            "COALESCE((SELECT AVG(score) FROM rating WHERE food_id = food.id), 0) AS rating, " +
            "COALESCE((SELECT COUNT(*) FROM favorite WHERE food_id = food.id), 0) AS favoriteCount, " +
            "EXISTS(SELECT 1 FROM favorite WHERE user_id = #{userId} AND food_id = food.id) AS isFavorite " +
            "FROM food WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Food> selectByIds(@Param("ids") List<Integer> ids, @Param("userId") Integer userId);

    @Select("<script>" +
            "SELECT id, name, user_id, category, tags, image_url, description, ingredients, steps, tips, " +
            "creator_score, status, reject_reason, created_time " +
            "FROM food WHERE user_id = #{userId} " +
            "<if test='status != null and status != \"\"'> AND status = #{status} </if>" +
            "ORDER BY created_time DESC LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Food> selectByUserIdPage(@Param("userId") Integer userId,
                                  @Param("offset") Integer offset,
                                  @Param("pageSize") Integer pageSize,
                                  @Param("status") String status);

    @Select("<script>" +
            "SELECT COUNT(1) FROM food WHERE user_id = #{userId} " +
            "<if test='status != null and status != \"\"'> AND status = #{status} </if>" +
            "</script>")
    Long countByUserId(@Param("userId") Integer userId, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM food")
    Long countAll();

    @Select("SELECT COUNT(*) FROM food WHERE status != 'rejected'")
    Long countAllNotRejected();

    @Select("SELECT COUNT(*) FROM food WHERE status = 'pending'")
    Long countPending();

    @Select("SELECT COUNT(*) FROM food WHERE user_id = #{userId} AND status = 'rejected'")
    Long countRejectedByUserId(@Param("userId") Integer userId);
}