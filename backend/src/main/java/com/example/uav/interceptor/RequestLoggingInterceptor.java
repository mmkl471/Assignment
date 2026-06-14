package com.example.uav.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 请求日志拦截器
 *
 * 作用：记录每个 HTTP 请求的信息（方法、URI、IP、耗时）
 * 注册位置：WebMvcConfig 中配置
 *
 * 实现 HandlerInterceptor 接口的三个方法：
 *   1. preHandle - 请求处理前（记录开始时间）
 *   2. postHandle - 请求处理后（视图渲染前，一般不用）
 *   3. afterCompletion - 请求完成后（记录耗时）
 */
@Slf4j
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    // 存储请求开始时间的 key
    private static final String START_TIME_ATTR = "REQUEST_START_TIME";

    /**
     * 请求处理前执行
     * 记录请求开始时间，打印请求信息
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME_ATTR, startTime);
        String ip = getClientIp(request);
        String params = request.getQueryString() != null ? "?" + request.getQueryString() : "";
        log.info("[REQ] {} {} | IP={} | Params={}", request.getMethod(), request.getRequestURI() + params, ip, params);
        return true; // true 表示继续处理请求，false 表示拦截
    }

    /**
     * 请求处理后，视图渲染前执行
     * 当前不需要处理
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
        // 无需处理
    }

    /**
     * 请求完成后执行（最后执行）
     * 计算并打印请求耗时
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
        long cost = startTime != null ? System.currentTimeMillis() - startTime : -1;
        log.info("[RES] {} {} | Status={} | Cost={}ms",
                request.getMethod(), request.getRequestURI(), response.getStatus(), cost);
        if (ex != null) {
            log.error("[ERR] {} {} | Exception={}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        }
    }

    /**
     * 获取客户端真实 IP
     * 兼容反向代理场景（如 Nginx）
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
