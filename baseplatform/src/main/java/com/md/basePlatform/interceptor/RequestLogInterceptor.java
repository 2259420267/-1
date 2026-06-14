package com.md.basePlatform.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Enumeration;

public class RequestLogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final String START_TIME_ATTR = "startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME_ATTR, startTime);

        StringBuilder sb = new StringBuilder();
        sb.append("\n========== 请求开始 ==========\n");
        sb.append("请求URL: ").append(request.getRequestURL()).append("\n");
        sb.append("请求方法: ").append(request.getMethod()).append("\n");
        sb.append("请求IP: ").append(getClientIp(request)).append("\n");
        sb.append("请求URI: ").append(request.getRequestURI()).append("\n");
        sb.append("查询参数: ").append(request.getQueryString() != null ? request.getQueryString() : "").append("\n");
        sb.append("请求头:\n");

        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            sb.append("  ").append(headerName).append(": ").append(request.getHeader(headerName)).append("\n");
        }

        logger.info(sb.toString());
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        long startTime = (long) request.getAttribute(START_TIME_ATTR);
        long duration = System.currentTimeMillis() - startTime;

        StringBuilder sb = new StringBuilder();
        sb.append("请求完成 - URL: ").append(request.getRequestURI());
        sb.append(", 耗时: ").append(duration).append("ms");
        sb.append(", HTTP状态: ").append(response.getStatus());
        if (ex != null) {
            sb.append(", 异常: ").append(ex.getMessage());
        }
        sb.append("\n========== 请求结束 ==========");

        logger.info(sb.toString());
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
