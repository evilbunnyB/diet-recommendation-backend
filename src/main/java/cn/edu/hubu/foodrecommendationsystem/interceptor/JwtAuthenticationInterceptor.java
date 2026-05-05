package cn.edu.hubu.foodrecommendationsystem.interceptor;

import cn.edu.hubu.foodrecommendationsystem.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证拦截器：
 *  - 从请求头 Authorization 中解析 token
 *  - 校验通过后，将 userId / username 放到 request 属性中
 */
@Component
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String uri = request.getRequestURI();
        String method = request.getMethod();
        if (uri.contains("/user/login") || uri.contains("/user/register") || uri.contains("/admin/login")) {
            return true;  // 放行，不需要 token
        }
        // 放行其他不需要登录的接口
        if (uri.startsWith("/error")) {
            return true;
        }

        // 放行公开查询接口：美食列表和详情（匿名用户可访问）
        boolean publicFoodGet = "GET".equalsIgnoreCase(method)
                && ("/api/food/list".equals(uri) || uri.matches("^/api/food/\\d+$"));
        // 放行公开查询接口：菜品平均分
        boolean publicRatingGet = "GET".equalsIgnoreCase(method)
                && uri.matches("^/api/rating/avg/\\d+$");
        // 放行公开查询接口：菜品点赞数
        boolean publicLikeCountGet = "GET".equalsIgnoreCase(method)
                && uri.matches("^/api/like/count/\\d+$");
        // 放行公开查询接口：某道菜评论分页列表
        boolean publicCommentListGet = "GET".equalsIgnoreCase(method)
                && uri.matches("^/api/comment/list/\\d+$");
        // 放行公开查询接口：预设兴趣标签
        boolean publicTagPresetGet = "GET".equalsIgnoreCase(method)
                && "/api/tag/preset".equals(uri);

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.isEmpty()) {
            if (publicFoodGet || publicRatingGet || publicLikeCountGet || publicCommentListGet
                    || publicTagPresetGet) {
                return true;
            }
            unauthorized(response, "缺少Authorization请求头");
            return false;
        }

        String token = authHeader;
        if (authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        try {
            Integer userId = JwtUtil.getUserIdFromToken(token);
            String username = JwtUtil.getUsernameFromToken(token);
            String role = JwtUtil.getRoleFromToken(token);
            if (userId == null || username == null) {
                unauthorized(response, "无效的token");
                return false;
            }
            // 存入 request 作用域，后续 Controller 可直接取用
            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUsername", username);
            request.setAttribute("currentUserRole", role);
            return true;
        } catch (Exception e) {
            unauthorized(response, "token解析失败或已过期");
            return false;
        }
    }

    private void unauthorized(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"msg\":\"" + msg + "\",\"data\":null}");
    }
}