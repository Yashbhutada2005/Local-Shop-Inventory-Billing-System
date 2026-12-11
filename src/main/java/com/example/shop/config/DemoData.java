package com.example.shop.config;
import com.example.shop.service.*;
import com.example.shop.repository.*;
import com.example.shop.model.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
@Configuration @Profile("demo")
public class DemoData {
 @Bean CommandLineRunner seedDemo(CatalogService c,SaleService s,SupplierRepository suppliers,PurchaseService receiving){return args->{
  if(!c.all().isEmpty())return;
  Product rice=c.create("890100100001","Basmati rice · 1 kg",new BigDecimal("120.00"),24,5);
  Product tea=c.create("TEA-250","Assam tea · 250 g",new BigDecimal("145.00"),12,4);
  Product milk=c.create("MILK-1L","Fresh milk · 1 L",new BigDecimal("60.00"),8,5);
  Product oil=c.create("OIL-1L","Sunflower oil · 1 L",new BigDecimal("155.00"),3,5);
  c.create("SUGAR-1","Sugar · 1 kg",new BigDecimal("45.00"),16,5);
  c.create("ATTA-5","Whole wheat atta · 5 kg",new BigDecimal("260.00"),9,3);
  c.create("BISCUIT-1","Butter biscuits · 200 g",new BigDecimal("35.00"),4,5);
  c.create("COFFEE-100","Instant coffee · 100 g",new BigDecimal("190.00"),10,3);
  Supplier supplier=new Supplier();supplier.setName("Pune Wholesale Foods");supplier.setContact("Demo supplier");suppliers.save(supplier);
  receiving.receive(supplier.getId(),rice.getId(),10,new BigDecimal("90.00"));
  Sale first=s.create(List.of(new SaleService.LineInput(rice.getId(),2),new SaleService.LineInput(tea.getId(),1)),new BigDecimal("5"),BigDecimal.ZERO);
  s.create(List.of(new SaleService.LineInput(milk.getId(),4),new SaleService.LineInput(oil.getId(),1)));
  s.create(List.of(new SaleService.LineInput(tea.getId(),2),new SaleService.LineInput(rice.getId(),1)));
  s.returnItem(first.getId(),first.getItems().get(0).getId(),1);
 };}
}
