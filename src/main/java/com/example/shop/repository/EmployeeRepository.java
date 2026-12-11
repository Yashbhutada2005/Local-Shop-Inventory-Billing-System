package com.example.shop.repository;
import com.example.shop.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
 java.util.Optional<Employee> findByUsernameIgnoreCase(String username);
}
