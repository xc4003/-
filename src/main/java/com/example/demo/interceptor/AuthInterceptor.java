package com.example.demo.interceptor;

import com.example.demo.util.JwtUtil;
import com.example.demo.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录拦截器
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取Token
        String token = request.getHeader("Authorization");

        if (token == null || !token.startsWith("Bearer ")) {
            sendError(response, "请先登录");
            return false;
        }

        token = token.substring(7);

        if (!JwtUtil.isValid(token)) {
            sendError(response, "Token无效或已过期");
            return false;
        }

        // 将用户信息存入请求属性
        request.setAttribute("userId", JwtUtil.getUserId(token));
        request.setAttribute("phone", JwtUtil.getPhone(token));

        return true;
    }

    private void sendError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Result<Void> result = Result.fail(message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}