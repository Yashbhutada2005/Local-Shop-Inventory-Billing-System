package com.example.shop.controller;
import com.example.shop.model.*;
import com.example.shop.repository.*;
import com.example.shop.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin")
public class OperationsController {
 private final CatalogService catalog;private final SaleService sales;private final SupplierRepository suppliers;
 private final PurchaseRepository purchases;private final StockMovementRepository movements;private final PurchaseService receiving;
 public OperationsController(CatalogService c,SaleService s,SupplierRepository r,PurchaseRepository p,StockMovementRepository m,PurchaseService receiving){catalog=c;sales=s;suppliers=r;purchases=p;movements=m;this.receiving=receiving;}
 @GetMapping("/reports") public String reports(@RequestParam(required=false) LocalDate from,@RequestParam(required=false) LocalDate to,Model model){
  if(from==null)from=LocalDate.now().withDayOfMonth(1);if(to==null)to=LocalDate.now();
  final LocalDate start=from,end=to;
  var filtered=sales.all().stream().filter(s->!s.getCreatedAt().toLocalDate().isBefore(start)&&!s.getCreatedAt().toLocalDate().isAfter(end)).toList();
  model.addAttribute("sales",filtered);model.addAttribute("from",from);model.addAttribute("to",to);
  model.addAttribute("gross",filtered.stream().map(Sale::getTotal).reduce(BigDecimal.ZERO,BigDecimal::add));
  model.addAttribute("refunds",filtered.stream().map(Sale::getRefundTotal).reduce(BigDecimal.ZERO,BigDecimal::add));
  model.addAttribute("net",filtered.stream().map(Sale::getNetTotal).reduce(BigDecimal.ZERO,BigDecimal::add));
  Map<LocalDate,BigDecimal> daily=new TreeMap<>();for(Sale sale:filtered)daily.merge(sale.getCreatedAt().toLocalDate(),sale.getNetTotal(),BigDecimal::add);
  model.addAttribute("daily",daily);return "reports";
 }
 @GetMapping("/stock-history") public String history(Model model){model.addAttribute("movements",movements.findAll(org.springframework.data.domain.Sort.by("id").descending()));return "stock-history";}
 @GetMapping("/purchases") public String purchases(Model model){model.addAttribute("suppliers",suppliers.findAll());model.addAttribute("products",catalog.active());model.addAttribute("purchases",purchases.findAll(org.springframework.data.domain.Sort.by("id").descending()));return "purchases";}
 @PostMapping("/suppliers") public String supplier(@RequestParam String name,@RequestParam(defaultValue="") String contact,RedirectAttributes r){
  if(name.isBlank()||name.length()>120||contact.length()>200){r.addFlashAttribute("error","Enter a supplier name (up to 120 characters) and contact (up to 200).");}
  else{Supplier s=new Supplier();s.setName(name.trim());s.setContact(contact.trim());suppliers.save(s);r.addFlashAttribute("success","Supplier added.");}return "redirect:/admin/purchases";
 }
 @PostMapping("/purchases") public String receive(@RequestParam long supplierId,@RequestParam long productId,@RequestParam int quantity,@RequestParam BigDecimal cost,RedirectAttributes r){
  try{receiving.receive(supplierId,productId,quantity,cost);r.addFlashAttribute("success","Purchase recorded and stock received.");}
  catch(IllegalArgumentException|ArithmeticException ex){r.addFlashAttribute("error",ex.getMessage());}return "redirect:/admin/purchases";
 }
}
