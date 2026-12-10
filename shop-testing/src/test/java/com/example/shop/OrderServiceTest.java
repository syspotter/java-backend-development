package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.shop.PaymentGateway.PaymentResult;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-10T05:00:00Z");
    private static final List<Item> TWO_NOTEBOOKS = List.of(new Item("NOTE-2", 12_000, 2));

    @Mock
    OrderRepository repository;

    @Mock
    PaymentGateway payments;

    @Mock
    Notifier notifier;

    @Captor
    ArgumentCaptor<Order> savedOrder;

    private OrderService service;

    @BeforeEach
    void createService() {
        service = new OrderService(repository, payments, notifier,
                new PriceCalculator(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void approvedPaymentSavesAndNotifies() {
        when(payments.charge("asha", 24_000)).thenReturn(new PaymentResult(true, "PAY-1"));
        when(repository.save(any(Order.class))).thenAnswer(call -> call.<Order>getArgument(0).withId("ORD-1"));

        Order order = service.place("asha", TWO_NOTEBOOKS, null);

        assertThat(order).isEqualTo(new Order("ORD-1", "asha", 24_000, "PAY-1", NOW));
        verify(notifier).send("asha", "Order ORD-1 confirmed");
    }

    @Test
    void savesAnOrderWithoutIdAndWithTheDiscountedTotal() {
        when(payments.charge(anyString(), anyLong())).thenReturn(new PaymentResult(true, "PAY-2"));
        when(repository.save(any(Order.class))).thenAnswer(call -> call.<Order>getArgument(0).withId("ORD-2"));

        service.place("meera", TWO_NOTEBOOKS, "WELCOME50");

        verify(repository).save(savedOrder.capture());
        Order unsaved = savedOrder.getValue();
        assertThat(unsaved.id()).isNull();
        assertThat(unsaved.totalPaise()).isEqualTo(19_000);
        assertThat(unsaved.placedAt()).isEqualTo(NOW);
    }

    @Test
    void declinedPaymentSavesNothingAndSendsNothing() {
        when(payments.charge("ravi", 24_000)).thenReturn(new PaymentResult(false, null));

        assertThatThrownBy(() -> service.place("ravi", TWO_NOTEBOOKS, null))
                .isInstanceOf(PaymentDeclinedException.class)
                .hasMessage("payment declined for ravi");

        verify(repository, never()).save(any());
        verifyNoInteractions(notifier);
    }

    @Test
    void gatewayErrorReachesTheCaller() {
        when(payments.charge(anyString(), anyLong())).thenThrow(new IllegalStateException("gateway timeout"));

        assertThatThrownBy(() -> service.place("kiran", TWO_NOTEBOOKS, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("gateway timeout");

        verifyNoInteractions(repository, notifier);
    }

    @Test
    void chargesBeforeSavingAndSavesBeforeNotifying() {
        when(payments.charge(anyString(), anyLong())).thenReturn(new PaymentResult(true, "PAY-3"));
        when(repository.save(any(Order.class))).thenAnswer(call -> call.<Order>getArgument(0).withId("ORD-3"));

        service.place("asha", TWO_NOTEBOOKS, null);

        InOrder steps = inOrder(payments, repository, notifier);
        steps.verify(payments).charge("asha", 24_000);
        steps.verify(repository).save(any(Order.class));
        steps.verify(notifier).send("asha", "Order ORD-3 confirmed");
    }
}
