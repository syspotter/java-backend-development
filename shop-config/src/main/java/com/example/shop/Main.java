package com.example.shop;

import com.example.shop.config.AppConfig;
import com.example.shop.config.LiteReportConfig;
import com.example.shop.config.ReportConfig;
import java.time.Clock;
import java.util.Arrays;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {

    public static void main(String[] args) {
        System.out.println("== 1. Starting the container");
        try (var context = new AnnotationConfigApplicationContext()) {
            context.register(AppConfig.class);
            context.registerBean("storeInfo", StoreInfo.class,
                    () -> new StoreInfo("Syspotter Shop", "INR"));
            context.refresh();

            System.out.println("== 2. Where each bean came from");
            for (String name : context.getBeanDefinitionNames()) {
                BeanDefinition definition = context.getBeanFactory().getBeanDefinition(name);
                if (definition.getRole() != BeanDefinition.ROLE_APPLICATION) {
                    continue;
                }
                String source = definition.getFactoryMethodName() == null
                        ? definition.getBeanClassName()
                        : definition.getFactoryBeanName() + "." + definition.getFactoryMethodName() + "()";
                System.out.println("  " + name + " <- " + source);
            }
            System.out.println("  aliases of auditLog: " + Arrays.toString(context.getAliases("auditLog")));

            System.out.println("== 3. Using the beans");
            OrderService orders = context.getBean(OrderService.class);
            System.out.println("  " + orders.place("PEN-7", 2, "upi"));

            System.out.println("== 4. Full mode: one Clock");
            Clock clock = context.getBean(Clock.class);
            Report daily = context.getBean("dailyReport", Report.class);
            Report weekly = context.getBean("weeklyReport", Report.class);
            System.out.println("  same Clock everywhere: "
                    + (daily.clock() == clock && weekly.clock() == clock));
            System.out.println("  ReportConfig bean class: "
                    + context.getBean(ReportConfig.class).getClass().getSimpleName());

            System.out.println("== 5. Looking beans up");
            System.out.println("  " + context.getBean(StoreInfo.class));
            System.out.println("  payment beans: " + context.getBeansOfType(PaymentMethod.class).keySet());
            String coupons = context.getBeanProvider(Coupons.class)
                    .getIfAvailable(() -> new Coupons("none")).code();
            System.out.println("  coupons: " + coupons);
            tryLookup(() -> context.getBean(Report.class));
            tryLookup(() -> context.getBean("discounts"));

            System.out.println("== 6. Lite mode: a new Clock per call");
            try (var lite = new AnnotationConfigApplicationContext(LiteReportConfig.class)) {
                Report liteDaily = lite.getBean("dailyReport", Report.class);
                System.out.println("  same Clock everywhere: "
                        + (liteDaily.clock() == lite.getBean(Clock.class)));
            }

            System.out.println("== 7. Closing the container");
        }
    }

    private static void tryLookup(Runnable lookup) {
        try {
            lookup.run();
        } catch (BeansException e) {
            System.out.println("  " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
