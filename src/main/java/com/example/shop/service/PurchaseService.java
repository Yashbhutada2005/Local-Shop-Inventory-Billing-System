package com.example.shop.service;
import com.example.shop.model.*;
import com.example.shop.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PurchaseService {
 private final ProductRepository products; private final SupplierRepository suppliers;
 private final PurchaseRepository purchases; private final StockLedger ledger;
 public PurchaseService(ProductRepository p,SupplierRepository s,PurchaseRepository r,StockLedger l){products=p;suppliers=s;purchases=r;ledger=l;}
 @Transactional public void receive(long supplierId,long productId,int quantity,BigDecimal cost){
  if(quantity<1||cost==null||cost.signum()<0||cost.scale()>2||cost.precision()>12) throw new IllegalArgumentException("Use a positive whole quantity and a valid cost with at most two decimals.");
  Supplier s=suppliers.findById(supplierId).orElseThrow(()->new IllegalArgumentException("Supplier not found."));
  Product p=products.lockById(productId).orElseThrow(()->new IllegalArgumentException("Product not found."));
  if(!p.isActive()) throw new IllegalArgumentException("Restore the product before receiving stock.");
  p.changeStock(quantity); Purchase receipt=new Purchase();receipt.setSupplierId(s.getId());receipt.setSupplierName(s.getName());
  receipt.setProductId(p.getId());receipt.setProductName(p.getName());receipt.setQuantity(quantity);receipt.setUnitCost(cost);receipt.setOccurredAt(LocalDateTime.now());
  purchases.save(receipt);ledger.record(p,quantity,"Purchase from "+s.getName());
 }
}
