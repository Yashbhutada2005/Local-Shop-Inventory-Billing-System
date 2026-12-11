package com.example.shop.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@Entity
@Table(name="suppliers")
public class Supplier {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 public Long getId(){return id;}
 @Column(nullable=false,length=120) private String name;
 public String getName(){return name;}
 public void setName(String value){name=value;}
 @Column(length=200) private String contact;
 public String getContact(){return contact;}
 public void setContact(String value){contact=value;}
}
