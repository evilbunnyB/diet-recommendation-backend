package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.Food;
import cn.edu.hubu.foodrecommendationsystem.entity.Rating;
import cn.edu.hubu.foodrecommendationsystem.entity.UserTag;
import cn.edu.hubu.foodrecommendationsystem.mapper.*;
import cn.edu.hubu.foodrecommendationsystem.service.RecommendService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    private static final int COLD_START_THRESHOLD = 5;
    private static final int TOP_K_NEIGHBORS = 10;
    private static final int MIN_NEIGHBOR_RATING = 4;
    
    // 推荐权重配置（可在配置文件中设置）
    private static final double COLLABORATIVE_WEIGHT = 0.6;
    private static final double TAG_WEIGHT = 0.4;
    private static final int MAX_RECOMMEND_COUNT = 100;

    @Resource
    private RecommendMapper recommendMapper;

    @Resource
    private RatingMapper ratingMapper;

    @Resource
    private FavoriteMapper favoriteMapper;

    @Resource
    private UserTagMapper userTagMapper;

    @Resource
    private FoodMapper foodMapper;

    @Resource
    private LikeRecordMapper likeRecordMapper;

    @Override
    public Map<String, Object> recommend(Integer userId, Integer page, Integer pageSize) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        int currentPage = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;

        Long ratingCount = ratingMapper.countUserRatings(userId);
        int rc = ratingCount == null ? 0 : ratingCount.intValue();

        List<Food> fullList;
        if (rc >= COLD_START_THRESHOLD) {
            fullList = recommendByHybrid(userId);
        } else {
            fullList = recommendByTags(userId);
//            if (fullList.isEmpty()) {
//                fullList = recommendPopularApproved(userId);
//            }
        }

        // 随机打乱列表顺序，每次请求返回不同的推荐顺序
        Collections.shuffle(fullList);
        
        long total = fullList.size();
        int offset = (currentPage - 1) * size;
        if (offset >= fullList.size()) {
            return buildPageResult(Collections.emptyList(), total, currentPage, size);
        }
        int toIndex = Math.min(offset + size, fullList.size());
        List<Food> slice = fullList.subList(offset, toIndex);
        return buildPageResult(slice, total, currentPage, size);
    }

    /**
     * 加权混合推荐：协同过滤 + 标签推荐
     */
    private List<Food> recommendByHybrid(Integer userId) {
        // 计算每种推荐方法的贡献数量
        int totalCount = MAX_RECOMMEND_COUNT;
        int collaborativeCount = (int) Math.round(totalCount * COLLABORATIVE_WEIGHT);
        int tagCount = (int) Math.round(totalCount * TAG_WEIGHT);

        // 获取协同过滤推荐
        List<Food> collaborativeList = recommendByCollaborativeFiltering(userId);
        // 限制数量
        if (collaborativeList.size() > collaborativeCount) {
            collaborativeList = collaborativeList.subList(0, collaborativeCount);
        }

        // 获取标签推荐
        List<Food> tagList = recommendByTags(userId);
        // 限制数量
        if (tagList.size() > tagCount) {
            tagList = tagList.subList(0, tagCount);
        }

        // 合并去重
        Map<Integer, Food> uniqueMap = new LinkedHashMap<>();
        // 先添加协同过滤结果（权重更高）
        for (Food food : collaborativeList) {
            if (food != null && food.getId() != null) {
                uniqueMap.putIfAbsent(food.getId(), food);
            }
        }
        // 再添加标签推荐结果
        for (Food food : tagList) {
            if (food != null && food.getId() != null) {
                uniqueMap.putIfAbsent(food.getId(), food);
            }
        }

        // 如果总数不足，用热门推荐补充
        List<Food> hybridList = new ArrayList<>(uniqueMap.values());
//        if (hybridList.size() < totalCount) {
//            List<Food> popularList = recommendPopularApproved(userId);
//            for (Food food : popularList) {
//                if (food != null && food.getId() != null && !uniqueMap.containsKey(food.getId())) {
//                    hybridList.add(food);
//                    if (hybridList.size() >= totalCount) {
//                        break;
//                    }
//                }
//            }
//        }

        return hybridList;
    }

    /**
     * 冷启动：按用户兴趣标签匹配 food.category 或 food.tags（已审核）
     */
    private List<Food> recommendByTags(Integer userId) {
        List<UserTag> tags = userTagMapper.selectByUserId(userId);
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 获取用户已评分、已收藏和已点赞的美食ID，排除这些美食
        Set<Integer> exclude = new HashSet<>();
        List<Integer> ratedFoods = ratingMapper.selectFoodIdsByUserId(userId);
        if (ratedFoods != null) {
            exclude.addAll(ratedFoods);
        }
        List<Integer> favFoods = favoriteMapper.selectFoodIdsByUserId(userId);
        if (favFoods != null) {
            exclude.addAll(favFoods);
        }
        List<Integer> likedFoods = likeRecordMapper.selectFoodIdsByUserId(userId);
        if (likedFoods != null) {
            exclude.addAll(likedFoods);
        }
        
        Map<Integer, Food> unique = new LinkedHashMap<>();
        for (UserTag tag : tags) {
            if (tag.getTagName() == null || tag.getTagName().trim().isEmpty()) {
                continue;
            }
            List<Food> matched = foodMapper.selectApprovedByTagOrCategory(tag.getTagName().trim(), userId);
            if (matched == null) {
                continue;
            }
            for (Food f : matched) {
                if (f != null && f.getId() != null && !exclude.contains(f.getId())) {
                    unique.putIfAbsent(f.getId(), f);
                }
            }
        }
        List<Food> list = new ArrayList<>(unique.values());
        list.sort(Comparator.comparing(Food::getCreatedTime, Comparator.nullsLast(Comparator.reverseOrder())));
        Collections.shuffle(list);
        return list;
    }

    /**
     * 协同过滤：余弦相似度，TopK 邻居，收集邻居高分菜品，排除已评/已收藏
     */
    private List<Food> recommendByCollaborativeFiltering(Integer currentUserId) {
        List<Rating> all = ratingMapper.selectAll();
        if (all == null || all.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Integer, Map<Integer, Integer>> userToFoodScores = new HashMap<>();
        Set<Integer> allFoodIds = new HashSet<>();
        for (Rating r : all) {
            if (r.getUserId() == null || r.getFoodId() == null || r.getScore() == null) {
                continue;
            }
            userToFoodScores
                    .computeIfAbsent(r.getUserId(), k -> new HashMap<>())
                    .put(r.getFoodId(), r.getScore());
            allFoodIds.add(r.getFoodId());
        }

        Map<Integer, Integer> currentRatings = userToFoodScores.get(currentUserId);
        if (currentRatings == null || currentRatings.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> allFoodIdList = new ArrayList<>(allFoodIds);

        List<NeighborSim> neighbors = new ArrayList<>();
        for (Map.Entry<Integer, Map<Integer, Integer>> e : userToFoodScores.entrySet()) {
            Integer otherId = e.getKey();
            if (otherId.equals(currentUserId)) {
                continue;
            }
            double sim = cosineSimilarity(currentRatings, e.getValue(), allFoodIdList);
            if (sim > 0) {
                neighbors.add(new NeighborSim(otherId, sim));
            }
        }
        neighbors.sort(Comparator.comparingDouble((NeighborSim n) -> n.sim).reversed());
        List<NeighborSim> topK = neighbors.stream()
                .limit(TOP_K_NEIGHBORS)
                .collect(Collectors.toList());

        Set<Integer> exclude = new HashSet<>();
        List<Integer> ratedFoods = ratingMapper.selectFoodIdsByUserId(currentUserId);
        if (ratedFoods != null) {
            exclude.addAll(ratedFoods);
        }
        List<Integer> favFoods = favoriteMapper.selectFoodIdsByUserId(currentUserId);
        if (favFoods != null) {
            exclude.addAll(favFoods);
        }
        List<Integer> likedFoods = likeRecordMapper.selectFoodIdsByUserId(currentUserId);
        if (likedFoods != null) {
            exclude.addAll(likedFoods);
        }

        Map<Integer, Double> foodRecScore = new HashMap<>();
        for (NeighborSim nb : topK) {
            Map<Integer, Integer> otherRatings = userToFoodScores.get(nb.userId);
            if (otherRatings == null) {
                continue;
            }
            for (Map.Entry<Integer, Integer> fe : otherRatings.entrySet()) {
                Integer foodId = fe.getKey();
                Integer score = fe.getValue();
                if (score == null || score < MIN_NEIGHBOR_RATING) {
                    continue;
                }
                if (exclude.contains(foodId)) {
                    continue;
                }
                foodRecScore.merge(foodId, nb.sim * score, Double::sum);
            }
        }

        if (foodRecScore.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> orderedFoodIds = foodRecScore.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Food> foods = loadFoodsByIdsPreserveOrder(orderedFoodIds, currentUserId);
        return foods.stream()
                .filter(f -> "approved".equalsIgnoreCase(f.getStatus()))
                .collect(Collectors.toList());
    }

    private List<Food> loadFoodsByIdsPreserveOrder(List<Integer> orderedIds, Integer userId) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Food> rows = foodMapper.selectByIds(orderedIds, userId);
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Integer, Food> byId = rows.stream().collect(Collectors.toMap(Food::getId, f -> f, (a, b) -> a));
        List<Food> out = new ArrayList<>();
        for (Integer id : orderedIds) {
            Food f = byId.get(id);
            if (f != null) {
                out.add(f);
            }
        }
        return out;
    }

    /**
     * 全站已审核美食兜底（按时间倒序）
     */
    private List<Food> recommendPopularApproved(Integer userId) {
        Long total = foodMapper.countApproved();
        long n = total == null ? 0L : total;
        if (n <= 0) {
            return Collections.emptyList();
        }
        List<Food> list = foodMapper.selectApprovedPage(0, (int) Math.min(n, 500), userId);
        
        // 排除用户已评分、已收藏和已点赞的美食
        Set<Integer> exclude = new HashSet<>();
        List<Integer> ratedFoods = ratingMapper.selectFoodIdsByUserId(userId);
        if (ratedFoods != null) {
            exclude.addAll(ratedFoods);
        }
        List<Integer> favFoods = favoriteMapper.selectFoodIdsByUserId(userId);
        if (favFoods != null) {
            exclude.addAll(favFoods);
        }
        List<Integer> likedFoods = likeRecordMapper.selectFoodIdsByUserId(userId);
        if (likedFoods != null) {
            exclude.addAll(likedFoods);
        }
        
        // 过滤排除列表中的美食
        List<Food> filteredList = list.stream()
                .filter(food -> food != null && food.getId() != null && !exclude.contains(food.getId()))
                .collect(Collectors.toList());
        
        // 随机打乱列表顺序，每次请求返回不同的推荐顺序
        Collections.shuffle(filteredList);
        return filteredList;
    }

    private static double cosineSimilarity(Map<Integer, Integer> u,
                                           Map<Integer, Integer> v,
                                           List<Integer> allFoodIds) {
        double dot = 0;
        double nu = 0;
        double nv = 0;
        for (Integer fid : allFoodIds) {
            double a = u.getOrDefault(fid, 0);
            double b = v.getOrDefault(fid, 0);
            dot += a * b;
            nu += a * a;
            nv += b * b;
        }
        if (nu < 1e-12 || nv < 1e-12) {
            return 0;
        }
        return dot / (Math.sqrt(nu) * Math.sqrt(nv));
    }

    private static Map<String, Object> buildPageResult(List<Food> list, long total, int page, int pageSize) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", list);
        map.put("total", total);
        map.put("page", page);
        map.put("pageSize", pageSize);
        return map;
    }

    private static final class NeighborSim {
        final int userId;
        final double sim;

        NeighborSim(int userId, double sim) {
            this.userId = userId;
            this.sim = sim;
        }
    }
}
