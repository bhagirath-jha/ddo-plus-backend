package com.example.ddo.employee.domain.repository;

import com.example.ddo.employee.domain.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query(value = "SELECT * FROM \"WTT_Employee\" e WHERE (:id IS NULL OR e.id = :id) ORDER BY e.id DESC",
           nativeQuery = true)
    List<Employee> findByFilters(@Param("id") Long id);
}
