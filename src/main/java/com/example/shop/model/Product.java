package com.example.shop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(columnNames = "sku"))
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private int reorderLevel;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private Long version;

    protected Product() { }

    public Product(String sku, String name, BigDecimal price, int stock, int reorderLevel) {
        update(sku, name, price, stock, reorderLevel);
    }

    public void update(String sku, String name, BigDecimal price, int stock, int reorderLevel) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }

    public void changeStock(int amount) {
        this.stock = Math.addExact(this.stock, amount);
    }

    public void setActive(boolean active) { this.active = active; }
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public int getReorderLevel() { return reorderLevel; }
    public boolean isActive() { return active; }
    public boolean isLowStock() { return active && stock <= reorderLevel; }
}
