package com.example.shop.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales")
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<SaleItem> items = new ArrayList<>();

    private BigDecimal discountPercent;
    private BigDecimal taxPercent;
    public BigDecimal getDiscountPercent(){return discountPercent==null?BigDecimal.ZERO:discountPercent;}
    public BigDecimal getTaxPercent(){return taxPercent==null?BigDecimal.ZERO:taxPercent;}
    public void setRates(BigDecimal discount,BigDecimal tax){
        if(discount==null||tax==null||discount.signum()<0||tax.signum()<0||discount.compareTo(new BigDecimal("100"))>0||tax.compareTo(new BigDecimal("100"))>0||discount.scale()>2||tax.scale()>2)
            throw new IllegalArgumentException("Discount and tax must be between 0 and 100, with at most 2 decimals.");
        discountPercent=discount;taxPercent=tax;
    }
    private BigDecimal adjusted(BigDecimal subtotal){
        BigDecimal discount=subtotal.multiply(getDiscountPercent()).divide(new BigDecimal("100"),2,java.math.RoundingMode.HALF_UP);
        BigDecimal taxable=subtotal.subtract(discount);
        BigDecimal tax=taxable.multiply(getTaxPercent()).divide(new BigDecimal("100"),2,java.math.RoundingMode.HALF_UP);
        return taxable.add(tax).setScale(2,java.math.RoundingMode.HALF_UP);
    }
    public BigDecimal getSubtotal(){return total;}
    public BigDecimal getRefundTotal(){return getTotal().subtract(getNetTotal());}
    public Sale() { }

    public void addItem(Product product, int quantity) {
        SaleItem item = new SaleItem(this, product, quantity);
        items.add(item);
        total = total.add(item.getLineTotal());
    }

    public BigDecimal getNetTotal() {
        return adjusted(items.stream().map(SaleItem::getNetLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getTotal() { return adjusted(total); }
    public List<SaleItem> getItems() { return items; }
}
