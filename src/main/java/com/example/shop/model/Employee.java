package com.example.shop.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@Entity
@Table(name="employees")
public class Employee {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 public Long getId(){return id;}
 @Column(nullable=false,unique=true,length=80) private String username;
 public String getUsername(){return username;}
 public void setUsername(String value){username=value;}
 @Column(nullable=false) private String passwordHash;
 public String getPasswordHash(){return passwordHash;}
 public void setPasswordHash(String value){passwordHash=value;}
  private boolean active;
 public boolean getActive(){return active;}
 public void setActive(boolean value){active=value;}
  private String role;
 public String getRole(){return role;}
 public void setRole(String value){role=value;}
}
