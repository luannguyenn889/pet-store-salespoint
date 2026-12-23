package org.example.config;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.example.catalog.PetProduct;
import org.example.catalog.PetProductCatalog;
import org.example.catalog.PetType;
import org.example.catalog.ProductCategory;
import org.example.inventory.StockReceipt;
import org.example.inventory.StockReceiptRepository;
import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Nạp dữ liệu sản phẩm và tồn kho mẫu theo kịch bản demo đề tài 11 khi hồ sơ {@code demo} được kích hoạt.
 * Gồm mã {@code CAT-01} (50.000 đ, tồn 2 gói), mã thức ăn hết hạn {@code CAT-EXP-01} và sản phẩm ngừng bán {@code ACC-BIRD-01}.
 */
@Component
@Profile("demo")
@Order(20)
class PetShopDataInitializer implements DataInitializer {
    private static final String VND = "VND";

    private final PetProductCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final StockReceiptRepository stockReceipts;

    PetShopDataInitializer(
            PetProductCatalog catalog,
            UniqueInventory<UniqueInventoryItem> inventory,
            StockReceiptRepository stockReceipts) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.stockReceipts = stockReceipts;
    }

    @Override
    public void initialize() {
        if (!catalog.findAll().isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();

        PetProduct cat01 = create("CAT-01", "Thức ăn hạt mèo Royal Canin Indoor", 50_000,
                ProductCategory.FOOD, PetType.CAT, 1000, today.plusMonths(8),
                "Thức ăn hạt cho mèo nuôi trong nhà, giàu chất xơ.", 2, true);

        create("CAT-EXP-01", "Pate mèo Whiskas Cá Biển (Hết hạn mẫu)", 18_000,
                ProductCategory.FOOD, PetType.CAT, 85, today.minusDays(15),
                "Dữ liệu mẫu kiểm tra quy tắc chặn bán thực phẩm quá hạn (BR-03).", 10, true);

        create("DOG-01", "Hạt Royal Canin Mini Adult", 320_000,
                ProductCategory.FOOD, PetType.DOG, 2000, today.plusMonths(6),
                "Hạt dinh dưỡng cho chó trưởng thành giống nhỏ.", 3, true);

        create("DOG-02", "Bánh thưởng chó vị bò", 20_000,
                ProductCategory.FOOD, PetType.DOG, 150, today.plusMonths(5),
                "Bánh thưởng huấn luyện cho chó mọi lứa tuổi.", 15, true);

        create("TOY-CAT-01", "Cần câu mèo lông vũ chuông", 45_000,
                ProductCategory.TOY, PetType.CAT, 65, null,
                "Đồ chơi tương tác giúp mèo vận động.", 8, true);

        create("TOY-DOG-01", "Bóng cao su gai gặm sạch răng", 55_000,
                ProductCategory.TOY, PetType.DOG, 120, null,
                "Cao su thiên nhiên an toàn, hỗ trợ làm sạch răng chó.", 20, true);

        create("ACC-CAT-01", "Cát vệ sinh đậu nành 6L", 135_000,
                ProductCategory.ACCESSORY, PetType.CAT, 2500, null,
                "Cát đậu nành khử mùi, vón cục nhanh.", 0, true);

        create("FOOD-FISH-01", "Cám hạt nổi TetraMin", 78_000,
                ProductCategory.FOOD, PetType.FISH, 100, today.plusMonths(9),
                "Thức ăn hạt nổi cho cá cảnh nhiệt đới.", 12, true);

        create("ACC-BIRD-01", "Cóng ăn tự động lồng chim", 35_000,
                ProductCategory.ACCESSORY, PetType.BIRD, 90, null,
                "Sản phẩm mẫu ở trạng thái ngừng kinh doanh (BR-02).", 5, false);

        create("ACC-SM-01", "Bình nước bi cho Hamster", 40_000,
                ProductCategory.ACCESSORY, PetType.SMALL_PET, 80, null,
                "Bình nước chống rò rỉ dành cho thú nhỏ.", 10, true);

        if (stockReceipts.count() == 0) {
            stockReceipts.save(new StockReceipt(
                    cat01.getId().toString(),
                    cat01.getSku(),
                    cat01.getName(),
                    2,
                    "manager",
                    LocalDateTime.now().minusDays(2),
                    "Khởi tạo tồn kho mẫu ban đầu"));
        }
    }

    private PetProduct create(
            String sku,
            String name,
            long priceVnd,
            ProductCategory category,
            PetType petType,
            Integer weightGrams,
            LocalDate expiryDate,
            String description,
            int initialStock,
            boolean active) {
        PetProduct product = new PetProduct(
                sku, name, Money.of(priceVnd, VND), category, petType, weightGrams, expiryDate, description);
        if (!active) {
            product.discontinue();
        }
        PetProduct saved = catalog.save(product);
        inventory.save(new UniqueInventoryItem(saved, Quantity.of(initialStock)));
        return saved;
    }
}
