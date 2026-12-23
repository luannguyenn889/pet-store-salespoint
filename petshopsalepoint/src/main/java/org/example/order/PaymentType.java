package org.example.order;

import org.example.checkout.PaymentStrategy;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.PaymentMethod;

/**
 * Các phương thức thanh toán mô phỏng của cửa hàng thú cưng (theo đặc tả Q01).
 */
public enum PaymentType implements PaymentStrategy {
    CASH("Tiền mặt") {
        @Override
        public PaymentMethod toPaymentMethod() {
            return Cash.CASH;
        }
    },
    BANK_TRANSFER("Chuyển khoản"),
    CARD("Thẻ");

    private final String label;

    PaymentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public PaymentMethod toPaymentMethod() {
        return new SimulatedPaymentMethod(name());
    }

    public static PaymentType fromPaymentMethod(PaymentMethod method) {
        if (method == null || method instanceof Cash) {
            return CASH;
        }
        String text = method.toString();
        if (text.contains(BANK_TRANSFER.name())) {
            return BANK_TRANSFER;
        }
        if (text.contains(CARD.name())) {
            return CARD;
        }
        return CASH;
    }

    public static final class SimulatedPaymentMethod extends PaymentMethod {
        private static final long serialVersionUID = 1L;
        private final String code;

        public SimulatedPaymentMethod(String description) {
            super(description);
            this.code = description;
        }

        @Override
        public String toString() {
            return code;
        }
    }
}
