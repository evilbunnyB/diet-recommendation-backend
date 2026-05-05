package cn.edu.hubu.foodrecommendationsystem.service.impl;

import cn.edu.hubu.foodrecommendationsystem.entity.VisitRecord;
import cn.edu.hubu.foodrecommendationsystem.mapper.VisitRecordMapper;
import cn.edu.hubu.foodrecommendationsystem.service.VisitRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VisitRecordServiceImpl implements VisitRecordService {

    @Resource
    private VisitRecordMapper visitRecordMapper;

    @Override
    public void recordVisit(Integer userId, String ip, String pagePath) {
        VisitRecord visitRecord = new VisitRecord();
        visitRecord.setUserId(userId);
        visitRecord.setIp(ip);
        visitRecord.setPagePath(pagePath);
        visitRecord.setVisitTime(LocalDateTime.now());
        visitRecordMapper.insert(visitRecord);
    }

    @Override
    public Map<String, Object> getVisitTrend(Integer days) {
        int daysCount = days == null || days < 1 ? 7 : days;
        LocalDateTime startDate = LocalDate.now().minusDays(daysCount - 1).atStartOfDay();

        List<Map<String, Object>> records = visitRecordMapper.selectVisitTrend(startDate);

        // 生成日期列表
        List<String> dates = new ArrayList<>();
        for (int i = daysCount - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            dates.add(date.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd")));
        }

        // 生成访问量列表
        List<Integer> counts = new ArrayList<>();
        Map<String, Integer> recordMap = new HashMap<>();
        for (Map<String, Object> record : records) {
            recordMap.put((String) record.get("date"), ((Number) record.get("count")).intValue());
        }

        for (String date : dates) {
            counts.add(recordMap.getOrDefault(date, 0));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    @Override
    public Long getTotalVisits() {
        return visitRecordMapper.countAll();
    }
}
