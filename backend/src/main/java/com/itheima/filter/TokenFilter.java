package com.itheima.filter;

import com.itheima.utils.CurrentHolder;
import com.itheima.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 令牌过滤器
 */
@Slf4j
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        //1.获取请求url
        String requestURI = httpRequest.getRequestURI();

        //2.判断请求url是否包含login，如果是，则放行
        if (requestURI.contains("login")) {
            log.info("登录请求，放行");
            chain.doFilter(httpRequest, httpResponse);
            return;
        }

        //3.获取请求头中的令牌
        String token = httpRequest.getHeader("token");

        //4.判断令牌是否存在，如果不存在，响应401
        if(token == null || token.isEmpty()){
            log.info("令牌为空。响应401");
            httpResponse.setStatus(401);
            return;
        }

        //5.解析token，如果解析失败，响应401
        try {
            Claims claims = JwtUtils.parseJWT(token);

            Integer empId = Integer.valueOf(claims.get("id").toString());
            CurrentHolder.setCurrentId(empId);
            log.info("当前登录员工ID:：{},将其存入ThreadLocal", empId);
        } catch (Exception e) {
            log.info("令牌解析失败。响应401");
            httpResponse.setStatus(401);
            return;
        }

        //6.放行
        chain.doFilter(httpRequest, httpResponse);

        //7.移除ThreadLocal中的数据
        CurrentHolder.remove();
    }
}
