package com.noteapp.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    // to intercept all methods in controller and service packages
    @Pointcut("execution(* com.noteapp.controller..*(..)) || execution(* com.noteapp.service..*(..))")
    public void appMethods() {
    }


    //before method execution
    @Before("appMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Entering: {} with arguments = {}", joinPoint.getSignature(), joinPoint.getArgs());
    }

    // after method execution
    @After("appMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("Exiting: {}", joinPoint.getSignature());
    }

    // around advice to measure execution time
    @Around("appMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed(); //execute method

        long duration = System.currentTimeMillis() - start;
        log.info("Execution time of {} :: {} ms", joinPoint.getSignature(), duration);

        return result;
    }
}
