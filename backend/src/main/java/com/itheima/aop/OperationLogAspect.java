package com.itheima.aop;

import com.itheima.mapper.OperateLogMapper;
import com.itheima.pojo.OperateLog;
import com.itheima.utils.CurrentHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperateLogMapper operationLogMapper;

    @Around("@annotation(com.itheima.anno.Log)")
    public Object logOperation(ProceedingJoinPoint pjp) throws Throwable {
        // 获取方法执行开始的时间
        long startTime = System.currentTimeMillis();

        Object result = pjp.proceed();

        long endTime = System.currentTimeMillis();
        long costTime = endTime - startTime;

        //构建日志实体
        OperateLog olog = new OperateLog();
        olog.setOperateEmpId(getCurrentUserId()); // 设置当前操作员工ID
        olog.setOperateTime(LocalDateTime.now()); // 设置操作时间
        olog.setClassName(pjp.getSignature().getDeclaringTypeName()); // 设置类名
        olog.setMethodName(pjp.getSignature().getName()); // 设置方法名
        olog.setMethodParams(maskSensitive(Arrays.toString(pjp.getArgs()))); // 设置方法参数（敏感字段打码）
        olog.setReturnValue(result != null ? result.toString() : "void"); // 设置返回值
        olog.setCostTime(costTime); // 设置耗时

        //保存日志
        log.info("记录操作日志: {}", olog);
        operationLogMapper.insert(olog);

        return result;
    }

    // 日志参数中密码等敏感字段打码，避免明文落库
    private String maskSensitive(String params) {
        return params.replaceAll("(?i)(password\\s*=\\s*)[^,\\])}]+", "$1******");
    }

    private Integer getCurrentUserId() {
        // 从当前登录用户中获取用户ID
        return CurrentHolder.getCurrentId();
    }
}
