package org.example.order;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.money.MonetaryAmount;

public final class OrderViews {
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Locale VI_VN = Locale.of("vi", "VN");

    private OrderViews() {
    }

    public static String formatVnd(MonetaryAmount amount) {
        if (amount == null) {
            return "0 ₫";
        }
        BigDecimal number = amount.getNumber().numberValue(BigDecimal.class);
        NumberFormat nf = NumberFormat.getNumberInstance(VI_VN);
        nf.setMaximumFractionDigits(0);
        return nf.format(number) + " ₫";
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "—" : dateTime.format(DATE_TIME_FORMAT);
    }

    public record OrderSummaryView(
            String id,
            String shortId,
            String createdAtFormatted,
            String sellerUsername,
            PaymentType paymentType,
            int totalQuantity,
            String totalFormatted,
            String statusLabel) {
    }

    public record OrderLineView(
            String productId,
            String productName,
            String unitPriceFormatted,
            long quantity,
            String lineTotalFormatted) {
    }

    public record OrderDetailView(
            String id,
            String shortId,
            String createdAtFormatted,
            String sellerUsername,
            PaymentType paymentType,
            String statusLabel,
            int totalQuantity,
            String totalFormatted,
            List<OrderLineView> lines) {
    }

    public record OrderDashboardSummary(
            String todayRevenueFormatted,
            long todayOrderCount,
            long totalOrderCount,
            long cashCount,
            long transferCount,
            long cardCount,
            List<OrderSummaryView> recentOrders) {
    }
}
