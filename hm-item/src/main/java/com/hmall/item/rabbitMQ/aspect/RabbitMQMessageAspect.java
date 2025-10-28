package com.hmall.item.rabbitMQ.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
/**
 * @Author: lixiang
 * @CreateDate: 2025/8/21 17:34
 * @Version: 1.0
 * @Description:
 */

@Aspect
@Slf4j
@Component
public class RabbitMQMessageAspect {

    @Pointcut("execution(* com.hmall..controller.*(..)) &&  @annotation(com.hmall.item.annotation.SendMessageToMQ)")
    public void pointCut() {}

    @AfterReturning(pointcut = "pointCut()")
    public void afterReturning(JoinPoint joinPoint) {

    }
}
