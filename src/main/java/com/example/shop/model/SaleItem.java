package com.example.shop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "sale_items")
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int returnedQuantity;

    protected SaleItem() { }

    public SaleItem(Sale sale, Product product, int quantity) {
        this.sale = sale;
        this.productId = product.getId();
        this.productName = product.getName();
        this.sku = product.getSku();
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
    }

    public void returnQuantity(int amount) {
        if (amount < 1 || amount > quantity - returnedQuantity) {
            throw new IllegalArgumentException("Return quantity exceeds the remaining sold quantity.");
        }
        returnedQuantity += amount;
    }

    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    public BigDecimal getNetLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity - returnedQuantity));
    }
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSku() { return sku; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getReturnedQuantity() { return returnedQuantity; }
    public int getRemainingReturnable() { return quantity - returnedQuantity; }
}
