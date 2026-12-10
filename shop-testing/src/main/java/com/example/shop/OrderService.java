package com.example.shop;

import java.time.Clock;
import java.util.List;

public class OrderService {

    private final OrderRepository repository;
    private final PaymentGateway payments;
    private final Notifier notifier;
    private final PriceCalculator calculator;
    private final Clock clock;

    public OrderService(OrderRepository repository, PaymentGateway payments, Notifier notifier,
                        PriceCalculator calculator, Clock clock) {
        this.repository = repository;
        this.payments = payments;
        this.notifier = notifier;
        this.calculator = calculator;
        this.clock = clock;
    }

    public Order place(String customer, List<Item> items, String coupon) {
        long total = calculator.total(items, coupon);
        PaymentGateway.PaymentResult payment = payments.charge(customer, total);
        if (!payment.approved()) {
            throw new PaymentDeclinedException(customer);
        }
        Order saved = repository.save(new Order(null, customer, total, payment.paymentId(), clock.instant()));
        notifier.send(customer, "Order " + saved.id() + " confirmed");
        return saved;
    }
}
