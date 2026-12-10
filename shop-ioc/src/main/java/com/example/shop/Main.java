package com.example.shop;

import java.util.Arrays;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {

    public static void main(String[] args) {
        System.out.println("== 1. Starting the container");
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("== 2. Our beans");
            Arrays.stream(context.getBeanDefinitionNames())
                    .filter(name -> !name.startsWith("org.springframework"))
                    .sorted()
                    .forEach(name -> System.out.println("  " + name));

            System.out.println("== 3. Using a bean");
            context.getBean(OrderService.class).place("asha");

            System.out.println("== 4. @Qualifier picks the SMS notifier");
            context.getBean(UrgentAlerts.class).stockLow("PEN-7");

            System.out.println("== 5. A List gets every Notifier");
            context.getBean(Broadcaster.class).announce("sale starts Friday");

            System.out.println("== 6. Singleton and prototype scopes");
            System.out.println("  same OrderService twice: "
                    + (context.getBean(OrderService.class) == context.getBean(OrderService.class)));
            System.out.println("  receipts: " + context.getBean(Receipt.class).number()
                    + ", " + context.getBean(Receipt.class).number());

            System.out.println("== 7. Closing the container");
        }
    }
}
