package com.chen.chenojbackendserviceclient.aop;

import com.chen.chenojbackendcommon.annotation.AuthCheck;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.exception.BusinessException;
import com.chen.chenojbackendserviceclient.service.UserFeignClient;
import com.chen.model.entity.User;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 权限校验切面：拦截标注了 @AuthCheck 的方法
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserFeignClient userFeignClient;

    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        // 未指定角色，不需要校验
        if (StringUtils.isBlank(mustRole)) {
            return joinPoint.proceed();
        }
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        // 非 Web 上下文（如内部 Feign 调用、定时任务），放行
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        User loginUser = userFeignClient.getLoginUser(request);
        if (loginUser == null || !mustRole.equals(loginUser.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return joinPoint.proceed();
    }
}