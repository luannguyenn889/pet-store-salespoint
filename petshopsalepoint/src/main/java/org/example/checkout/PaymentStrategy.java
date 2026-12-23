package org.example.checkout;

import org.salespointframework.payment.PaymentMethod;

/** Cách tạo phương thức thanh toán mô phỏng được Salespoint lưu cùng đơn. */
public interface PaymentStrategy {
    PaymentMethod toPaymentMethod();
}
