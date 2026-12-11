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
    @Autowired com.example.shop.repository.StockMovementRepository movements;
    @Autowired com.example.shop.repository.SupplierRepository suppliers;
    @Autowired com.example.shop.service.PurchaseService purchasing;

    @BeforeEach
    void clearDatabase() {
        movements.deleteAll();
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

    @Test void discountedTaxedReturnUsesOriginalRates() {
        Product p=catalog.create("TAX-1","Tea",new BigDecimal("100.00"),10,2);
        Sale sale=service.create(List.of(new LineInput(p.getId(),2)),new BigDecimal("10"),new BigDecimal("18"));
        assertEquals(new BigDecimal("212.40"),sale.getTotal());
        service.returnItem(sale.getId(),sale.getItems().get(0).getId(),1);
        assertEquals(new BigDecimal("106.20"),service.get(sale.getId()).getNetTotal());
    }

    @Test void failedSaleDoesNotLeaveStockHistory() {
        Product p=catalog.create("LOG-1","Tea",new BigDecimal("10.00"),2,1);
        long before=movements.count();
        assertThrows(IllegalArgumentException.class,()->service.create(List.of(new LineInput(p.getId(),3))));
        assertEquals(before,movements.count());
    }

    @Test void purchaseAddsStockAndAuditRecord() {
        Product p=catalog.create("BUY-1","Tea",new BigDecimal("10.00"),2,1);
        var supplier=new com.example.shop.model.Supplier();supplier.setName("Test supplier");supplier.setContact("");suppliers.save(supplier);
        purchasing.receive(supplier.getId(),p.getId(),5,new BigDecimal("7.00"));
        assertEquals(7,catalog.get(p.getId()).getStock());
        assertEquals(2,movements.count());
    }

    @Test void simultaneousSalesCannotOversell() throws Exception {
        Product p=catalog.create("RACE-1","Tea",new BigDecimal("10.00"),1,0);
        assertEquals(1,race(()->service.create(List.of(new LineInput(p.getId(),1)))));
        assertEquals(0,catalog.get(p.getId()).getStock());
        assertEquals(1,sales.count());
    }

    @Test void simultaneousReturnsCannotRestoreStockTwice() throws Exception {
        Product p=catalog.create("RET-1","Tea",new BigDecimal("10.00"),1,0);
        Sale sale=service.create(List.of(new LineInput(p.getId(),1)));
        assertEquals(1,race(()->service.returnItem(sale.getId(),sale.getItems().get(0).getId(),1)));
        assertEquals(1,catalog.get(p.getId()).getStock());
    }

    private int race(Runnable action) throws Exception {
        var pool=java.util.concurrent.Executors.newFixedThreadPool(2);
        var gate=new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.Callable<Integer> run=()->{gate.await();try{action.run();return 1;}catch(IllegalArgumentException expected){return 0;}};
        try {var a=pool.submit(run);var b=pool.submit(run);gate.countDown();return a.get(10,java.util.concurrent.TimeUnit.SECONDS)+b.get(10,java.util.concurrent.TimeUnit.SECONDS);}
        finally {pool.shutdownNow();}
    }
}
