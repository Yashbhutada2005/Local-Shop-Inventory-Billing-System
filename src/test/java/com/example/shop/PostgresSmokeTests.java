package com.example.shop;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.shop.service.*;
@EnabledIfEnvironmentVariable(named="TEST_POSTGRES_URL",matches=".+")
@SpringBootTest(properties={"spring.datasource.url=${TEST_POSTGRES_URL}","spring.datasource.username=${TEST_POSTGRES_USER}","spring.datasource.password=${TEST_POSTGRES_PASSWORD}","spring.jpa.hibernate.ddl-auto=create-drop","shop.admin.password=ci-only-password"})
class PostgresSmokeTests {
 @Autowired CatalogService catalog;@Autowired SaleService sales;
 @Test void postgresSaleAndReturn(){
  var product=catalog.create("PG-TEST","Postgres test",new BigDecimal("25.00"),3,1);
  var bill=sales.create(List.of(new SaleService.LineInput(product.getId(),2)));
  assertEquals(1,catalog.get(product.getId()).getStock());
  sales.returnItem(bill.getId(),bill.getItems().get(0).getId(),1);
  assertEquals(2,catalog.get(product.getId()).getStock());
  assertEquals(new BigDecimal("25.00"),sales.get(bill.getId()).getNetTotal());
 }
}
