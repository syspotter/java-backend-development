package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest(properties = "shop.demo=false")
@ExtendWith(OutputCaptureExtension.class)
class AspectsTest {

    @Autowired
    OrderService orders;

    @Autowired
    AuditLog auditLog;

    @BeforeEach
    void clearAuditLog() {
        auditLog.clear();
    }

    @Test
    void injectedBeanIsAClassBasedProxy() {
        assertThat(AopUtils.isAopProxy(orders)).isTrue();
        assertThat(AopUtils.isCglibProxy(orders)).isTrue();
        assertThat(orders).isInstanceOf(OrderService.class);
    }

    @Test
    void successfulCallIsTimedAndAudited(CapturedOutput output) {
        String id = orders.place("asha", 125_000);

        assertThat(auditLog.entries()).containsExactly("ORDER_PLACED " + id + " by asha");
        assertThat(output.getOut()).contains("OrderService.place(..) took");
    }

    @Test
    void failedCallIsAuditedAndTheExceptionStillReachesTheCaller() {
        assertThatThrownBy(() -> orders.place("meera", 0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(auditLog.entries()).containsExactly("ORDER_PLACED FAILED for meera: amount must be positive");
    }

    @Test
    void callsInsideTheSameBeanSkipTheAspects() {
        orders.placeAll("ravi", List.of(15_000L, 82_000L));

        assertThat(auditLog.entries()).isEmpty();
    }
}
