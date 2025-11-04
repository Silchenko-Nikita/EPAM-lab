package com.epam.logging;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Log4j2
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        LOGGER.info("Incoming request: [{} {}] {}", request.getMethod(), request.getRequestURI(), request.getQueryString());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (ex != null) {
            LOGGER.error("Request failed: [{} {}] status={} error={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), ex.getMessage(), ex);
        } else {
            LOGGER.info("Request completed: [{} {}] status={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus());
        }
    }
}
