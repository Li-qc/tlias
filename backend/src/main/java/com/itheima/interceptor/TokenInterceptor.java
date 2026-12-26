package com.itheima.interceptor;

import com.itheima.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 令牌拦截器
 */

@Slf4j
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

//        //1.获取请求url
//        String requestURI = request.getRequestURI();

        //2.判断请求url是否包含login，如果是，则放行
//        if (requestURI.contains("login")) {
//            log.info("登录请求，放行");
//            return true;
//        }

        //3.获取请求头中的令牌
        String token = request.getHeader("token");

        //4.判断令牌是否存在，如果不存在，响应401
        if(token == null || token.isEmpty()){
            log.info("令牌为空。响应401");
            response.setStatus(401);
            return false;
        }

        //5.解析token，如果解析失败，响应401
        try {
            JwtUtils.parseJWT(token);
        } catch (Exception e) {
            log.info("令牌解析失败。响应401");
            response.setStatus(401);
            return false;
        }

        //6.放行
        return true;

    }
}
