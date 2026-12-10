package com.example.shop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TraceAspect {

    private static final Logger log = LoggerFactory.getLogger(TraceAspect.class);

    @Pointcut("execution(* com.example.shop.PaymentService.charge(..))")
    void charge() {
    }

    @Around("charge()")
    public Object around(ProceedingJoinPoint call) throws Throwable {
        log.info("@Around, before proceed()");
        Object result = call.proceed();
        log.info("@Around, after proceed()");
        return result;
    }

    @Before("charge() && args(customer, amount)")
    public void before(String customer, long amount) {
        log.info("@Before, customer={} amount={}", customer, amount);
    }

    @AfterReturning(pointcut = "charge()", returning = "result")
    public void afterReturning(Object result) {
        log.info("@AfterReturning, result={}", result);
    }

    @AfterThrowing(pointcut = "charge()", throwing = "error")
    public void afterThrowing(Exception error) {
        log.info("@AfterThrowing, error={}", error.getMessage());
    }

    @After("charge()")
    public void after() {
        log.info("@After, runs either way");
    }
}
