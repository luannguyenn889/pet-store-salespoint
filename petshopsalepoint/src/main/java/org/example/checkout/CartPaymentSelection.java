package org.example.checkout;

import org.example.order.PaymentType;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class CartPaymentSelection {
    private PaymentType selected = PaymentType.CASH;

    public PaymentType getSelected() {
        return selected;
    }

    public void remember(String code) {
        for (PaymentType type : PaymentType.values()) {
            if (type.name().equals(code)) {
                select(type);
                return;
            }
        }
    }

    public void select(PaymentType type) {
        selected = type;
    }

    public void reset() {
        select(PaymentType.CASH);
    }
}
