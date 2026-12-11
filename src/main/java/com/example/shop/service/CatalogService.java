package com.example.shop.service;

import com.example.shop.model.Product;
import com.example.shop.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
    private final ProductRepository products;

    private final StockLedger ledger;
    public CatalogService(ProductRepository products, StockLedger ledger) { this.products = products; this.ledger=ledger; }

    public List<Product> all() { return products.findAllByOrderByNameAsc(); }
    public List<Product> active() { return products.findByActiveTrueOrderByNameAsc(); }
    public List<Product> lowStock() {
        return active().stream().filter(Product::isLowStock).toList();
    }

    public Product get(long id) {
        return products.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found."));
    }

    @Transactional
    public Product create(String sku, String name, BigDecimal price, int stock, int reorderLevel) {
        String code = cleanSku(sku);
        if (products.existsBySkuIgnoreCase(code)) {
            throw new IllegalArgumentException("This SKU is already used.");
        }
        Product product=products.save(new Product(code, cleanName(name), cleanPrice(price),
                nonNegative(stock, "Stock"), nonNegative(reorderLevel, "Reorder level")));
        ledger.record(product, stock, "Opening stock");
        return product;
    }

    @Transactional
    public Product update(long id, String sku, String name, BigDecimal price, int stock, int reorderLevel) {
        Product product = products.lockById(id).orElseThrow(() -> new IllegalArgumentException("Product not found."));
        int previousStock=product.getStock();
        String code = cleanSku(sku);
        if (!product.getSku().equalsIgnoreCase(code) && products.existsBySkuIgnoreCase(code)) {
            throw new IllegalArgumentException("This SKU is already used.");
        }
        product.update(code, cleanName(name), cleanPrice(price),
                nonNegative(stock, "Stock"), nonNegative(reorderLevel, "Reorder level"));
        if(stock!=previousStock) ledger.record(product, stock-previousStock, "Manual correction");
        return product;
    }

    @Transactional
    public void setActive(long id, boolean active) { get(id).setActive(active); }

    private String cleanSku(String value) {
        if (value == null || value.isBlank() || value.trim().length() > 40) {
            throw new IllegalArgumentException("SKU must be 1 to 40 characters.");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String cleanName(String value) {
        if (value == null || value.isBlank() || value.trim().length() > 120) {
            throw new IllegalArgumentException("Name must be 1 to 120 characters.");
        }
        return value.trim();
    }

    private BigDecimal cleanPrice(BigDecimal value) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        try {
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Price can have at most two decimal places.");
        }
    }

    private int nonNegative(int value, String label) {
        if (value < 0) throw new IllegalArgumentException(label + " cannot be negative.");
        return value;
    }
}
