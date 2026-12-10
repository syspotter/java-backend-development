package com.example.shop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class AuditAspect {

    private final AuditLog auditLog;

    public AuditAspect(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @AfterReturning(pointcut = "@annotation(audited)", returning = "result")
    public void success(JoinPoint call, Audited audited, Object result) {
        auditLog.record(audited.action() + " " + result + " by " + call.getArgs()[0]);
    }

    @AfterThrowing(pointcut = "@annotation(audited)", throwing = "error")
    public void failure(JoinPoint call, Audited audited, Exception error) {
        auditLog.record(audited.action() + " FAILED for " + call.getArgs()[0] + ": " + error.getMessage());
    }
}
