package com.aurora.scaffold.interceptor;

import com.aurora.scaffold.common.util.Toolbox;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;

/**
 * API调用日志拦截器
 */
@Slf4j
@Component
public class ApiLogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果是异步分发 (Async Dispatch)，则直接放行，不打印日志
        if (DispatcherType.ASYNC.equals(request.getDispatcherType())) {
            return true;
        }
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();

            // 获取请求的URL
            String uri = request.getRequestURI();
            String methodType = request.getMethod();

            // 获取控制器类名和方法名
            String controllerName = handlerMethod.getBeanType().getSimpleName();
            String methodName = method.getName();

            // 获取客户端IP地址
            String ip = Toolbox.getClientIP(request);


            // 打印详细日志
            log.info("API调用详情 -  IP:{} | 方法:{} | URI:{} | 控制器:{}.{}",
                    ip, methodType, uri, controllerName, methodName);
        }

        return true;
    }
}
