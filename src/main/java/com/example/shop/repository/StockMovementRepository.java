package com.example.shop.repository;
import com.example.shop.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StockMovementRepository extends JpaRepository<StockMovement,Long> { }
