package cn.edu.hubu.foodrecommendationsystem.controller;

import cn.edu.hubu.foodrecommendationsystem.common.Result;
import cn.edu.hubu.foodrecommendationsystem.service.VisitRecordService;
import cn.edu.hubu.foodrecommendationsystem.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/visits")
public class VisitRecordController {

    @Resource
    private VisitRecordService visitRecordService;

    /**
     * 记录访问
     */
    @PostMapping("/record")
    public Result<Void> recordVisit(@RequestBody RecordVisitRequest requestBody, HttpServletRequest request) {
        try {
            // 从请求头获取 token 并解析用户 ID
            String token = request.getHeader("Authorization");
            Integer userId = null;
            if (token != null && !token.trim().isEmpty()) {
                try {
                    userId = JwtUtil.getUserIdFromToken(token);
                } catch (Exception e) {
                    // token 无效，不影响访问记录
                }
            }

            // 获取客户端 IP
            String ip = getClientIP(request);

            // 获取访问路径
            String pagePath = requestBody == null ? "/" : requestBody.getPagePath();

            // 记录访问
            visitRecordService.recordVisit(userId, ip, pagePath);

            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public static class RecordVisitRequest {
        private String pagePath;

        public String getPagePath() {
            return pagePath;
        }

        public void setPagePath(String pagePath) {
            this.pagePath = pagePath;
        }
    }
}
