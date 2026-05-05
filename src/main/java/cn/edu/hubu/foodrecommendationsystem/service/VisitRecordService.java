package cn.edu.hubu.foodrecommendationsystem.service;

import java.util.Map;

public interface VisitRecordService {

    /**
     * 记录访问
     */
    void recordVisit(Integer userId, String ip, String pagePath);

    /**
     * 获取访问量趋势
     */
    Map<String, Object> getVisitTrend(Integer days);

    /**
     * 获取总访问量
     */
    Long getTotalVisits();
}
