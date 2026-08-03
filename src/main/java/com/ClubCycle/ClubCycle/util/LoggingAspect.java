package com.ClubCycle.ClubCycle.util;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Log method entry for service layer
     */
    @Before("execution(* com.ClubCycle.ClubCycle.service..*(..))")
    public void logBeforeService(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        logger.debug(">>> SERVICE METHOD START: {}.{}", className, methodName);
        logger.debug("    Parameters: {}", Arrays.toString(args));
    }

    /**
     * Log method exit for service layer
     */
    @After("execution(* com.ClubCycle.ClubCycle.service..*(..))")
    public void logAfterService(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        logger.debug("<<< SERVICE METHOD END: {}.{}", className, methodName);
    }

    /**
     * Log method execution time for service layer with return value
     */
    @Around("execution(* com.ClubCycle.ClubCycle.service..*(..))")
    public Object logAroundService(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        long startTime = System.currentTimeMillis();

        Object result = null;
        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            logger.info("✓ SERVICE: {}.{} executed in {}ms | Return: {}", 
                    className, methodName, duration, result);
            return result;
        } catch (Throwable e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("✗ SERVICE: {}.{} failed after {}ms | Error: {}", 
                    className, methodName, duration, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Log method entry for repository layer
     */
    @Before("execution(* com.ClubCycle.ClubCycle.repository..*(..))")
    public void logBeforeRepository(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        logger.debug(">>> DATABASE QUERY: {}.{}", className, methodName);
        logger.debug("    Parameters: {}", Arrays.toString(args));
    }

    /**
     * Log method execution time for repository layer
     */
    @Around("execution(* com.ClubCycle.ClubCycle.repository..*(..))")
    public Object logAroundRepository(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            logger.debug("✓ DATABASE: {}.{} executed in {}ms", className, methodName, duration);
            return result;
        } catch (Throwable e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("✗ DATABASE: {}.{} failed after {}ms | Error: {}", 
                    className, methodName, duration, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Log method entry for controller layer
     */
    @Before("execution(* com.ClubCycle.ClubCycle.controller..*(..))")
    public void logBeforeController(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        logger.debug(">>> CONTROLLER ENDPOINT: {}.{}", className, methodName);
        logger.debug("    Parameters: {}", Arrays.toString(args));
    }

    /**
     * Log method execution time for controller layer
     */
    @Around("execution(* com.ClubCycle.ClubCycle.controller..*(..))")
    public Object logAroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            logger.info("✓ ENDPOINT: {}.{} completed in {}ms", className, methodName, duration);
            return result;
        } catch (Throwable e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("✗ ENDPOINT: {}.{} failed after {}ms | Error: {}", 
                    className, methodName, duration, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Log exceptions
     */
    @AfterThrowing(pointcut = "execution(* com.ClubCycle.ClubCycle..*(..)) && !execution(* com.ClubCycle.ClubCycle.filter..*(..))", throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        logger.error("EXCEPTION in {}.{}: {} - {}", 
                className, methodName, 
                exception.getClass().getSimpleName(), 
                exception.getMessage(), 
                exception);
    }
}
