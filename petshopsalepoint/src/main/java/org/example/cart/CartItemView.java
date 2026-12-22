package org.example.cart;

public record CartItemView(
        String itemId,
        String productId,
        String productName,
        long unitPriceVnd,
        int quantity,
        long subtotalVnd
) {
}
