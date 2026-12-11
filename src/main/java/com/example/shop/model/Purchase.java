package com.example.shop.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@Entity
@Table(name="purchases")
public class Purchase {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 public Long getId(){return id;}
  private Long supplierId;
 public Long getSupplierId(){return supplierId;}
 public void setSupplierId(Long value){supplierId=value;}
  private String supplierName;
 public String getSupplierName(){return supplierName;}
 public void setSupplierName(String value){supplierName=value;}
  private Long productId;
 public Long getProductId(){return productId;}
 public void setProductId(Long value){productId=value;}
  private String productName;
 public String getProductName(){return productName;}
 public void setProductName(String value){productName=value;}
  private int quantity;
 public int getQuantity(){return quantity;}
 public void setQuantity(int value){quantity=value;}
 @Column(precision=12,scale=2) private BigDecimal unitCost;
 public BigDecimal getUnitCost(){return unitCost;}
 public void setUnitCost(BigDecimal value){unitCost=value;}
  private LocalDateTime occurredAt;
 public LocalDateTime getOccurredAt(){return occurredAt;}
 public void setOccurredAt(LocalDateTime value){occurredAt=value;}
}
