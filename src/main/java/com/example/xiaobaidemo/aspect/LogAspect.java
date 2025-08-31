package com.example.xiaobaidemo.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;




@Aspect
@Component
public class LogAspect {
    /**初始化
     * 为 LogAspect类提供一个日志记录器，后续可以通过 log.info()等方法输出日志。
     * LogAspect.class：传入当前类（LogAspect）的 Class 对象，让日志系统知道日志的来源（方便按类名过滤日志）。
     * 如果使用 Lombok，可以用 @Slf4j注解自动生成这行代码*/
    private static final Logger log= LoggerFactory.getLogger(LogAspect.class);


    @Around("execution(* com.example.xiaobaidemo.controller.*.*(..))")//定义切点，环绕通知加切点表达式
    //@Around("@annotation(org.springframework..web.bind.annatation.PostMapping)")//只记录@PostMapping方法
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable{
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("方法{}被调用，参数：{}",methodName,args);

        try{
            Object result = joinPoint.proceed();
            log.info("方法{}执行成功，结果：{}",methodName,result);
            return result;
        } catch(Exception e){
            log.info("方法{}执行异常，：{}",methodName,e.getMessage(),e);
            throw e;
        }
    }
}
