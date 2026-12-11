package com.example.shop.service;

import com.example.shop.model.Product;
import com.example.shop.model.Sale;
import com.example.shop.model.SaleItem;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.SaleRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SaleService {
    public record LineInput(long productId, int quantity) { }

    private final ProductRepository products;
    private final SaleRepository sales;

    private final StockLedger ledger;
    public SaleService(ProductRepository products, SaleRepository sales, StockLedger ledger) {
        this.ledger=ledger;
        this.products = products;
        this.sales = sales;
    }

    @Transactional
    public Sale create(List<LineInput> lines) { return create(lines, BigDecimal.ZERO, BigDecimal.ZERO); }

    @Transactional
    public Sale create(List<LineInput> lines, BigDecimal discount, BigDecimal tax) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Choose at least one product.");
        }
        Map<Long, Integer> quantities = new TreeMap<>();
        for (LineInput line : lines) {
            if (line.productId() < 1 || line.quantity() < 1) {
                throw new IllegalArgumentException("Each selected product needs a positive quantity.");
            }
            quantities.merge(line.productId(), line.quantity(), Math::addExact);
        }

        Sale sale = new Sale();
        sale.setRates(discount,tax);
        for (Map.Entry<Long, Integer> line : quantities.entrySet()) {
            Product product = products.lockById(line.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("A selected product was not found."));
            if (!product.isActive()) {
                throw new IllegalArgumentException(product.getName() + " is archived.");
            }
            if (product.getStock() < line.getValue()) {
                throw new IllegalArgumentException("Not enough stock for " + product.getName() + ".");
            }
            sale.addItem(product, line.getValue());
            product.changeStock(-line.getValue());
            ledger.record(product,-line.getValue(),"Sale");
        }
        return sales.save(sale);
    }

    @Transactional
    public void returnItem(long saleId, long itemId, int quantity) {
        Sale sale = sales.lockById(saleId).orElseThrow(() -> new IllegalArgumentException("Bill not found."));
        SaleItem item = sale.getItems().stream().filter(i -> i.getId().equals(itemId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Item is not on this bill."));
        if (quantity < 1 || quantity > item.getRemainingReturnable()) {
            throw new IllegalArgumentException("Return quantity must be within the remaining sold quantity.");
        }
        Product product = products.lockById(item.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        item.returnQuantity(quantity);
        product.changeStock(quantity);
        ledger.record(product,quantity,"Return: bill #"+saleId);
    }

    @Transactional(readOnly = true)
    public Sale get(long id) {
        return sales.findById(id).orElseThrow(() -> new IllegalArgumentException("Bill not found."));
    }

    @Transactional(readOnly = true)
    public List<Sale> all() { return new ArrayList<>(sales.findAllByOrderByCreatedAtDesc()); }

    @Transactional(readOnly = true)
    public BigDecimal netRevenue() {
        return all().stream().map(Sale::getNetTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
