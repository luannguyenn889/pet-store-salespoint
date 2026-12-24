package org.example.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.money.MonetaryAmount;

import org.example.account.CurrentUserService;
import org.example.order.OrderViews.OrderDashboardSummary;
import org.example.order.OrderViews.OrderDetailView;
import org.example.order.OrderViews.OrderLineView;
import org.example.order.OrderViews.OrderSummaryView;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * FR-10 (lưu đơn hàng hoàn tất kèm snapshot giá) và FR-12 (tra cứu lịch sử đơn theo vai trò).
 */
@Service
public class OrderService {
    private static final Role MANAGER_ROLE = Role.of("MANAGER");

    private final OrderManagement<Order> orderManagement;
    private final CurrentUserService currentUserService;
    private final UserAccountManagement userAccounts;

    public OrderService(
            OrderManagement<Order> orderManagement,
            CurrentUserService currentUserService,
            @Qualifier("persistentUserAccountManagement") UserAccountManagement userAccounts) {
        this.orderManagement = orderManagement;
        this.currentUserService = currentUserService;
        this.userAccounts = userAccounts;
    }

    /**
     * FR-10: Tạo đơn, ghi nhận thanh toán mô phỏng và hoàn tất đơn từ Cart của Salespoint.
     * Phải chạy trong @Transactional của luồng thanh toán để rollback khi thiếu tồn kho.
     */
    @PreAuthorize("hasRole('STAFF')")
    @Transactional
    public Order.OrderIdentifier createAndCompleteOrder(Cart cart, PaymentType paymentType) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng đang trống, không thể tạo đơn hàng.");
        }
        if (paymentType == null) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán.");
        }
        UserAccount seller = currentUserService.requireCurrentUser();
        Order order = new Order(seller.getId(), paymentType.toPaymentMethod());
        for (CartItem item : cart) {
            if (item.getQuantity().isZeroOrNegative()) {
                throw new IllegalArgumentException("Số lượng sản phẩm trong giỏ phải lớn hơn 0.");
            }
            order.addOrderLine(item.getProduct(), item.getQuantity());
        }
        return savePayAndComplete(order);
    }

    /**
     * FR-10: Tạo đơn, ghi nhận thanh toán mô phỏng và hoàn tất đơn từ danh sách sản phẩm và số lượng.
     */
    @PreAuthorize("hasRole('STAFF')")
    @Transactional
    public Order.OrderIdentifier createAndCompleteOrder(Map<Product, Quantity> items, PaymentType paymentType) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Danh sách sản phẩm trống, không thể tạo đơn hàng.");
        }
        if (paymentType == null) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán.");
        }
        UserAccount seller = currentUserService.requireCurrentUser();
        Order order = new Order(seller.getId(), paymentType.toPaymentMethod());
        for (Map.Entry<Product, Quantity> entry : items.entrySet()) {
            Quantity quantity = entry.getValue();
            if (entry.getKey() == null || quantity == null || quantity.isZeroOrNegative()) {
                throw new IllegalArgumentException("Sản phẩm hoặc số lượng không hợp lệ.");
            }
            order.addOrderLine(entry.getKey(), quantity);
        }
        return savePayAndComplete(order);
    }

    private Order.OrderIdentifier savePayAndComplete(Order order) {
        // Trong Salespoint 10, Priced.sumUp(empty) mặc định trả về ZERO_EURO; nếu không có phụ phí
        // sẽ gây lỗi lệch tiền tệ (VND/EUR) trong Order.getTotal() khi phát sự kiện OrderPaid.
        if (order.getAllChargeLines().isEmpty()) {
            order.addChargeLine(Money.of(0, "VND"), "Không phụ phí");
        }
        orderManagement.save(order);
        if (!orderManagement.payOrder(order)) {
            throw new IllegalStateException("Không thể ghi nhận trạng thái thanh toán cho đơn hàng.");
        }
        orderManagement.completeOrder(order);
        return order.getId();
    }

    /**
     * FR-12: Lấy danh sách đơn hàng đã hoàn tất theo vai trò (MANAGER: tất cả, STAFF: chỉ đơn của mình).
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<OrderSummaryView> findVisibleOrders(String keyword, String paymentFilter) {
        UserAccount current = currentUserService.requireCurrentUser();
        boolean isManager = current.hasRole(MANAGER_ROLE);

        List<Order> base = isManager
                ? orderManagement.findBy(OrderStatus.COMPLETED).toList()
                : orderManagement.findBy(current).stream()
                        .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED)
                        .toList();

        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String normalizedPayment = paymentFilter == null ? "ALL" : paymentFilter.trim().toUpperCase(Locale.ROOT);

        return base.stream()
                .sorted(Comparator.comparing(Order::getDateCreated, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toSummary)
                .filter(v -> "ALL".equals(normalizedPayment) || normalizedPayment.isEmpty()
                        || v.paymentType().name().equals(normalizedPayment))
                .filter(v -> normalizedKeyword.isEmpty()
                        || v.id().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || v.shortId().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || v.sellerUsername().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .toList();
    }

    /**
     * Tổng hợp số liệu đơn hàng cho trang chủ/dashboard theo đúng phạm vi vai trò (BR-10).
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public OrderDashboardSummary getDashboardSummary() {
        UserAccount current = currentUserService.requireCurrentUser();
        boolean isManager = current.hasRole(MANAGER_ROLE);

        List<Order> completed = (isManager
                ? orderManagement.findBy(OrderStatus.COMPLETED).toList()
                : orderManagement.findBy(current).stream()
                        .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED)
                        .toList())
                .stream()
                .sorted(Comparator.comparing(Order::getDateCreated, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        LocalDate today = LocalDate.now();
        List<Order> todayOrders = completed.stream()
                .filter(o -> o.getDateCreated() != null && o.getDateCreated().toLocalDate().isEqual(today))
                .toList();

        MonetaryAmount todayRevenue = Money.of(0, "VND");
        long cashCount = 0;
        long transferCount = 0;
        long cardCount = 0;
        for (Order order : todayOrders) {
            todayRevenue = todayRevenue.add(order.getTotal());
            PaymentType type = PaymentType.fromPaymentMethod(order.getPaymentMethod());
            switch (type) {
                case CASH -> cashCount++;
                case BANK_TRANSFER -> transferCount++;
                case CARD -> cardCount++;
            }
        }

        List<OrderSummaryView> recent = completed.stream()
                .limit(5)
                .map(this::toSummary)
                .toList();

        return new OrderDashboardSummary(
                OrderViews.formatVnd(todayRevenue),
                todayOrders.size(),
                completed.size(),
                cashCount,
                transferCount,
                cardCount,
                recent);
    }

    /**
     * FR-12: Lấy chi tiết một đơn hàng đã hoàn tất và kiểm tra quyền sở hữu (BR-10) với STAFF.
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public OrderDetailView getVisibleOrder(String rawOrderId) {
        if (rawOrderId == null || rawOrderId.isBlank()) {
            throw new OrderNotFoundException("Không tìm thấy đơn hàng.");
        }
        Order order = orderManagement.get(Order.OrderIdentifier.of(rawOrderId))
                .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED)
                .orElseThrow(() -> new OrderNotFoundException("Không tìm thấy đơn hàng đã hoàn tất."));

        UserAccount current = currentUserService.requireCurrentUser();
        boolean isManager = current.hasRole(MANAGER_ROLE);
        if (!isManager && !order.getUserAccountIdentifier().equals(current.getId())) {
            throw new AccessDeniedException("Bạn không có quyền xem đơn hàng của nhân viên khác.");
        }
        return toDetail(order);
    }

    private OrderSummaryView toSummary(Order order) {
        String fullId = order.getId().toString();
        return new OrderSummaryView(
                fullId,
                shortOrderId(fullId),
                OrderViews.formatDateTime(order.getDateCreated()),
                resolveUsername(order),
                PaymentType.fromPaymentMethod(order.getPaymentMethod()),
                sumQuantity(order),
                OrderViews.formatVnd(order.getTotal()),
                "Hoàn tất");
    }

    private OrderDetailView toDetail(Order order) {
        String fullId = order.getId().toString();
        List<OrderLineView> lines = order.getOrderLines().stream()
                .map(this::toLineView)
                .toList();
        return new OrderDetailView(
                fullId,
                shortOrderId(fullId),
                OrderViews.formatDateTime(order.getDateCreated()),
                resolveUsername(order),
                PaymentType.fromPaymentMethod(order.getPaymentMethod()),
                "Hoàn tất",
                sumQuantity(order),
                OrderViews.formatVnd(order.getTotal()),
                lines);
    }

    /**
     * Trong Salespoint 10, OrderLine.getPrice() lưu thành tiền cả dòng (đơn giá × số lượng).
     * Chia cho số lượng để hiển thị đúng đơn giá lúc bán.
     */
    private OrderLineView toLineView(OrderLine line) {
        BigDecimal qtyAmount = line.getQuantity().getAmount();
        MonetaryAmount lineTotal = line.getPrice();
        MonetaryAmount unitPrice = qtyAmount.signum() > 0 ? lineTotal.divide(qtyAmount) : lineTotal;
        return new OrderLineView(
                line.getProductIdentifier().toString(),
                line.getProductName(),
                OrderViews.formatVnd(unitPrice),
                qtyAmount.longValue(),
                OrderViews.formatVnd(lineTotal));
    }

    private int sumQuantity(Order order) {
        return order.getOrderLines().stream()
                .mapToInt(line -> line.getQuantity().getAmount().intValue())
                .sum();
    }

    private String resolveUsername(Order order) {
        return userAccounts.get(order.getUserAccountIdentifier())
                .map(UserAccount::getUsername)
                .orElse("Không xác định");
    }

    private static String shortOrderId(String fullId) {
        return fullId.length() > 8 ? fullId.substring(0, 8).toUpperCase(Locale.ROOT) : fullId.toUpperCase(Locale.ROOT);
    }
}
