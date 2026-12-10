package com.example.shop;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "shop.demo", havingValue = "true", matchIfMissing = true)
public class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    private final OrderService orders;
    private final PaymentService payments;
    private final AuditLog auditLog;

    public DemoRunner(OrderService orders, PaymentService payments, AuditLog auditLog) {
        this.orders = orders;
        this.payments = payments;
        this.auditLog = auditLog;
    }

    @Override
    public void run(String... args) {
        log.info("== 1. The injected bean is a proxy");
        log.info("class: {}", orders.getClass().getName());
        log.info("AOP proxy: {}, target: {}", AopUtils.isAopProxy(orders), AopUtils.getTargetClass(orders).getSimpleName());

        log.info("== 2. Timing and auditing a call");
        log.info("placed {}", orders.place("asha", 125_000));

        log.info("== 3. A failing call");
        try {
            orders.place("meera", 0);
        } catch (IllegalArgumentException e) {
            log.info("caller caught: {}", e.getMessage());
        }

        log.info("== 4. A call from inside the same bean");
        log.info("placed {}", orders.placeAll("ravi", List.of(15_000L, 82_000L)));

        log.info("== 5. Audit log");
        auditLog.entries().forEach(entry -> log.info("{}", entry));

        log.info("== 6. Advice order, success");
        payments.charge("asha", 125_000);

        log.info("== 7. Advice order, failure");
        try {
            payments.charge("meera", 2_000_000);
        } catch (IllegalStateException e) {
            log.info("caller caught: {}", e.getMessage());
        }
    }
}
