package com.example.ddo.customer.domain.repository;

import com.example.ddo.customer.domain.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByName(String name);

    @Query(value = "SELECT * FROM \"WTT_Customer\" c WHERE " +
           "(c.\"isDeleted\" IS NULL OR TRIM(c.\"isDeleted\") != 'true' OR UPPER(TRIM(c.\"isDeleted\")) != 'TRUE') AND " +
           "(:id IS NULL OR c.id = :id)",
           nativeQuery = true)
    List<Customer> findActiveCustomers(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Customer c WHERE c.name = :name AND (:excludeId IS NULL OR c.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    @Query(value = "SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM \"WTT_Project\" p WHERE " +
           "p.\"FK_WTT_Customer_ID\" = :customerId AND " +
           "(p.\"isDeleted\" IS NULL OR TRIM(p.\"isDeleted\") != 'true' OR UPPER(TRIM(p.\"isDeleted\")) != 'TRUE')",
           nativeQuery = true)
    boolean isReferencedByProjects(@Param("customerId") Long customerId);
}
