package org.example.cart;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
class DemoCartProducts implements ApplicationRunner {
    private final Catalog<Product> catalog;

    DemoCartProducts(Catalog<Product> catalog) {
        this.catalog = catalog;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!catalog.findAll().isEmpty()) {
            return;
        }
        save("Thức ăn mèo CAT-01", 50_000, "CAT", "FOOD");
        save("Bánh thưởng chó DOG-02", 20_000, "DOG", "FOOD");
        save("Pate mèo hết hạn (mẫu)", 18_000, "CAT", "FOOD", CartService.CATEGORY_EXPIRED);
        save("Vòng cổ ngừng bán (mẫu)", 45_000, "DOG", "ACCESSORY", CartService.CATEGORY_DISCONTINUED);
    }

    private void save(String name, long priceVnd, String... categories) {
        Product product = new Product(name, Money.of(priceVnd, "VND"), Metric.UNIT);
        for (String category : categories) {
            product.addCategory(category);
        }
        catalog.save(product);
    }
}
