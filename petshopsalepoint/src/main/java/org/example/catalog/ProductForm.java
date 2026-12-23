package org.example.catalog;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

/**
 * Form dữ liệu thêm mới và cập nhật thông tin sản phẩm (FR-04).
 */
public class ProductForm {
    private String sku;
    private String name;
    private Long priceVnd;
    private ProductCategory productCategory = ProductCategory.FOOD;
    private PetType petType = PetType.CAT;
    private Integer weightGrams;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;

    private String description;

    public static ProductForm from(PetProduct product) {
        ProductForm form = new ProductForm();
        form.setSku(product.getSku());
        form.setName(product.getName());
        form.setPriceVnd(product.getPriceVnd());
        form.setProductCategory(product.getProductCategory());
        form.setPetType(product.getPetType());
        form.setWeightGrams(product.getWeightGrams());
        form.setExpiryDate(product.getExpiryDate());
        form.setDescription(product.getDescription());
        return form;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getPriceVnd() {
        return priceVnd;
    }

    public void setPriceVnd(Long priceVnd) {
        this.priceVnd = priceVnd;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public PetType getPetType() {
        return petType;
    }

    public void setPetType(PetType petType) {
        this.petType = petType;
    }

    public Integer getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(Integer weightGrams) {
        this.weightGrams = weightGrams;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
