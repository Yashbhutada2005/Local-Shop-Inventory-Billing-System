package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.shop.model.Product;
import com.example.shop.model.Sale;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.SaleRepository;
import com.example.shop.service.CatalogService;
import com.example.shop.service.SaleService;
import com.example.shop.service.SaleService.LineInput;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:shoptest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "shop.admin.password=test-only-pass"
})
class SaleServiceTests {
    @Autowired CatalogService catalog;
    @Autowired SaleService service;
    @Autowired ProductRepository products;
    @Autowired SaleRepository sales;

    @BeforeEach
    void clearDatabase() {
        sales.deleteAll();
        products.deleteAll();
    }

    @Test
    void saleUpdatesStockAndTotal() {
        Product rice = catalog.create("rice-1", "Rice 1 kg", new BigDecimal("80.00"), 10, 2);
        Sale sale = service.create(List.of(new LineInput(rice.getId(), 3)));

        assertEquals(new BigDecimal("240.00"), sale.getTotal());
        assertEquals(7, catalog.get(rice.getId()).getStock());
        assertEquals(1, sales.count());
    }

    @Test
    void insufficientStockDoesNotCreateBill() {
        Product rice = catalog.create("RICE-1", "Rice", new BigDecimal("80.00"), 2, 1);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(List.of(new LineInput(rice.getId(), 3))));
        assertEquals(2, catalog.get(rice.getId()).getStock());
        assertEquals(0, sales.count());
    }

    @Test
    void failureOnSecondProductRollsBackFirstStockChange() {
        Product rice = catalog.create("RICE-1", "Rice", new BigDecimal("80.00"), 10, 2);
        Product milk = catalog.create("MILK-1", "Milk", new BigDecimal("40.00"), 1, 1);

        assertThrows(IllegalArgumentException.class, () -> service.create(List.of(
                new LineInput(rice.getId(), 2), new LineInput(milk.getId(), 3))));
        assertEquals(10, catalog.get(rice.getId()).getStock());
        assertEquals(1, catalog.get(milk.getId()).getStock());
        assertEquals(0, sales.count());
    }

    @Test
    void returnRestoresStockAndReducesNetSales() {
        Product rice = catalog.create("RICE-1", "Rice", new BigDecimal("80.00"), 10, 2);
        Sale sale = service.create(List.of(new LineInput(rice.getId(), 3)));
        long itemId = sale.getItems().get(0).getId();

        service.returnItem(sale.getId(), itemId, 2);
        assertEquals(9, catalog.get(rice.getId()).getStock());
        assertEquals(new BigDecimal("80.00"), service.get(sale.getId()).getNetTotal());
        assertThrows(IllegalArgumentException.class,
                () -> service.returnItem(sale.getId(), itemId, 2));
    }

    @Test
    void duplicateSkuIsRejected() {
        catalog.create("RICE-1", "Rice", new BigDecimal("80.00"), 5, 1);
        assertThrows(IllegalArgumentException.class,
                () -> catalog.create("rice-1", "Other rice", new BigDecimal("70.00"), 5, 1));
    }
}
