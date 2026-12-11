package com.example.shop.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@Entity
@Table(name="stock_movements")
public class StockMovement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 public Long getId(){return id;}
  private Long productId;
 public Long getProductId(){return productId;}
 public void setProductId(Long value){productId=value;}
  private String sku;
 public String getSku(){return sku;}
 public void setSku(String value){sku=value;}
  private String productName;
 public String getProductName(){return productName;}
 public void setProductName(String value){productName=value;}
  private int delta;
 public int getDelta(){return delta;}
 public void setDelta(int value){delta=value;}
  private int balance;
 public int getBalance(){return balance;}
 public void setBalance(int value){balance=value;}
  private String reason;
 public String getReason(){return reason;}
 public void setReason(String value){reason=value;}
  private String actor;
 public String getActor(){return actor;}
 public void setActor(String value){actor=value;}
  private LocalDateTime occurredAt;
 public LocalDateTime getOccurredAt(){return occurredAt;}
 public void setOccurredAt(LocalDateTime value){occurredAt=value;}
}
