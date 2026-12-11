package com.example.shop.config;

import com.example.shop.PaymentMethod;
import org.springframework.beans.factory.BeanRegistrar;
import org.springframework.beans.factory.BeanRegistry;
import org.springframework.core.env.Environment;

public class PaymentRegistrar implements BeanRegistrar {

    @Override
    public void register(BeanRegistry registry, Environment env) {
        String methods = env.getProperty("shop.payment-methods", "card,upi");
        for (String method : methods.split(",")) {
            registry.registerBean(method + "Payment", PaymentMethod.class,
                    spec -> spec.supplier(context -> new PaymentMethod(method)));
        }
    }
}
