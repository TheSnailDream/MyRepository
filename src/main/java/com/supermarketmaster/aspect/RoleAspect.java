package com.supermarketmaster.aspect;

import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;

// 权限切面

@Aspect
@Component
public class RoleAspect {

    @Before("@annotation(com.supermarketmaster.annotation.RequireRole)")
    public void checkRole(JoinPoint joinPoint) {
        // 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        String currentRole = (String) request.getAttribute("role");

        // 获取注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequireRole requireRole = method.getAnnotation(RequireRole.class);

        // 检查权限
        if (requireRole.value().length > 0) {
            boolean hasRole = Arrays.asList(requireRole.value()).contains(currentRole);
            if (!hasRole) {
                throw new BusinessException(403, "权限不足");
            }
        }
    }
}
