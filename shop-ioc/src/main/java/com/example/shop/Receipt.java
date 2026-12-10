package com.example.shop;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class Receipt {

    private static final AtomicInteger created = new AtomicInteger();

    private final int number = created.incrementAndGet();

    public int number() {
        return number;
    }
}
