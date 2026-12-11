package com.example.shop.repository;
import com.example.shop.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PurchaseRepository extends JpaRepository<Purchase,Long> { }
