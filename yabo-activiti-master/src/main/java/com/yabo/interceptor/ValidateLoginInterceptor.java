package com.yabo.interceptor;

import com.alibaba.fastjson.JSON;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.util.JwtUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

@Component
@Slf4j
public class ValidateLoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("authorization");
        String requestUtl = request.getRequestURI();
        if (StringUtils.isNotBlank(token)) {
            if (JwtUtil.isLocalDemoToken(token)) {
                if (isLoopback(request.getRemoteAddr())) {
                    return true;
                }
                log.error("请求：【{}】,本地演示token仅允许回环地址", requestUtl);
                printResult(response);
                return false;
            }
            Claims claims = JwtUtil.verifyJwt(token);
            Map<?, ?> dataMap = (Map<?, ?>) claims.get("data");
            if (dataMap.get("user_id") != null) {
                return true;
            } else {
                log.error("请求：【{}】,token无效", requestUtl);
                printResult(response);
            }
        } else {
            log.error("请求：【{}】,token不存在，用户未登录", requestUtl);
            printResult(response, "请求token不存在，用户未登录");
        }
        return false;
    }

    private boolean isLoopback(String remoteAddress) {
        try {
            return InetAddress.getByName(remoteAddress).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private void printResult(HttpServletResponse response) {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        try {
            writer = response.getWriter();
            Result result = ResultUtil.error(ResponseCodeEnum.INVALID_TOKEN);
            writer.print(JSON.toJSONString(result));
        } catch (IOException e) {

        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private void printResult(HttpServletResponse response, String msg) {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        try {
            writer = response.getWriter();
            Result result = ResultUtil.error(ResponseCodeEnum.INVALID_TOKEN, msg);
            writer.print(JSON.toJSONString(result));
        } catch (IOException e) {

        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }
}
