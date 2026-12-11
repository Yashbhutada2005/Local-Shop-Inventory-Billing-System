package com.example.shop.repository;

import com.example.shop.model.Sale;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findAllByOrderByCreatedAtDesc();
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select s from Sale s where s.id=:id")
    java.util.Optional<Sale> lockById(@org.springframework.data.repository.query.Param("id") long id);
}
