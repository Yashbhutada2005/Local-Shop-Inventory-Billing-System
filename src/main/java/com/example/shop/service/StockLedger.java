package com.example.shop.service;
import com.example.shop.model.*;
import com.example.shop.repository.StockMovementRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
@Service
public class StockLedger {
 private final StockMovementRepository repository;
 public StockLedger(StockMovementRepository repository){this.repository=repository;}
 public void record(Product p,int delta,String reason){
  StockMovement m=new StockMovement();m.setProductId(p.getId());m.setSku(p.getSku());m.setProductName(p.getName());
  m.setDelta(delta);m.setBalance(p.getStock());m.setReason(reason);m.setOccurredAt(LocalDateTime.now());
  var auth=SecurityContextHolder.getContext().getAuthentication();m.setActor(auth==null?"system":auth.getName());repository.save(m);
 }
}
