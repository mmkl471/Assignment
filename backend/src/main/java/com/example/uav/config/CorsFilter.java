package com.example.uav.config;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 *                      CorsFilter —— 跨域过滤器
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 【这个类是干什么的？】
 *   解决前后端分离时的"跨域"问题。
 *   它是一个 Servlet 过滤器，在 Shiro 安全过滤器之前执行，
 *   确保浏览器的 OPTIONS 预检请求不会被 Shiro 拦截。
 *
 * 【为什么需要它？】
 *   前后端分离后，前端（localhost:5173）和后端（localhost:8080）端口不同，
 *   浏览器会先发一个 OPTIONS 请求来"问"后端是否允许跨域。
 *   如果 Shiro 先拦截了这个 OPTIONS 请求，CORS 头就加不上去，
 *   浏览器就会报 "Network Error"。
 *
 *   → 类比：Shiro 是小区保安，CorsFilter 是保安队长提前下的通知。
 *     通知先贴出去（CORS 头），保安才知道快递员（前端请求）是允许进来的。
 *
 * 【一句话总结】
 *   在 Shiro 之前运行的 CORS 过滤器，专门给 OPTIONS 预检请求加上跨域头。
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)  // → 最高优先级，确保在 Shiro 之前执行
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // → 获取请求来源（前端地址）
        String origin = request.getHeader("Origin");

        // → 如果是前端开发服务器发来的请求，加上跨域头
        // → 支持 localhost:5173、localhost:5174 等常见开发端口
        if (origin != null && (
                origin.contains("localhost:5173") ||
                origin.contains("localhost:5174") ||
                origin.contains("localhost:5175") ||
                origin.contains("127.0.0.1:5173") ||
                origin.contains("127.0.0.1:5174") ||
                origin.contains("127.0.0.1:5175")
        )) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "*");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Max-Age", "3600");
        }

        // → 如果是 OPTIONS 预检请求，直接返回 200，不需要继续往下走
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // → 不是 OPTIONS 请求，继续执行后续的过滤器（Shiro 等）
        chain.doFilter(req, res);
    }
}
