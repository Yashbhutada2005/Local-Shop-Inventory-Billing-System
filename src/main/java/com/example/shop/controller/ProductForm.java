package com.example.shop.controller;

import com.example.shop.model.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ProductForm {
    @NotBlank(message = "Enter a SKU.")
    @Size(max = 40, message = "Use at most 40 characters.")
    private String sku;

    @NotBlank(message = "Enter a product name.")
    @Size(max = 120, message = "Use at most 120 characters.")
    private String name;

    @NotNull(message = "Enter a price.")
    @DecimalMin(value = "0.01", message = "Price must be above zero.")
    @Digits(integer = 10, fraction = 2, message = "Use at most two decimal places.")
    private BigDecimal price;

    @NotNull(message = "Enter stock.")
    @Min(value = 0, message = "Stock cannot be negative.")
    private Integer stock;

    @NotNull(message = "Enter a reorder level.")
    @Min(value = 0, message = "Reorder level cannot be negative.")
    private Integer reorderLevel;

    public static ProductForm from(Product product) {
        ProductForm form = new ProductForm();
        form.sku = product.getSku();
        form.name = product.getName();
        form.price = product.getPrice();
        form.stock = product.getStock();
        form.reorderLevel = product.getReorderLevel();
        return form;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }
}
