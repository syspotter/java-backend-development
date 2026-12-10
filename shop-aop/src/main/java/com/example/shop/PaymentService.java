package com.example.shop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    public String charge(String customer, long amountPaise) {
        log.info("charging {} paise to {}", amountPaise, customer);
        if (amountPaise > 1_000_000) {
            throw new IllegalStateException("limit exceeded");
        }
        return "PAY-" + customer;
    }
}
