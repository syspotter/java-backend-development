package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;

// Starts the real container from AppConfig and checks how it wired the beans.
@SpringJUnitConfig(AppConfig.class)
class ContainerTest {

    @Autowired
    ApplicationContext context;

    @Test
    void primaryBeanWinsWhenOneIsExpected() {
        assertThat(context.getBean(Notifier.class)).isInstanceOf(EmailNotifier.class);
    }

    @Test
    void qualifierSelectsANamedBean() {
        UrgentAlerts alerts = context.getBean(UrgentAlerts.class);
        assertThat(ReflectionTestUtils.getField(alerts, "notifier")).isInstanceOf(SmsNotifier.class);
    }

    @Test
    void listInjectionGetsEveryImplementation() {
        Broadcaster broadcaster = context.getBean(Broadcaster.class);
        List<?> notifiers = (List<?>) ReflectionTestUtils.getField(broadcaster, "notifiers");
        assertThat(notifiers).hasSize(2);
    }

    @Test
    void singletonIsSharedAndPrototypeIsNew() {
        assertThat(context.getBean(OrderService.class)).isSameAs(context.getBean(OrderService.class));
        assertThat(context.getBean(Receipt.class)).isNotSameAs(context.getBean(Receipt.class));
    }
}
