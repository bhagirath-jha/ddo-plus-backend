package com.example.ddo.paymentterm.domain.repository;

import com.example.ddo.paymentterm.domain.entity.PaymentTerm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTermRepository extends JpaRepository<PaymentTerm, Long> {

    Optional<PaymentTerm> findByName(String name);

    @Query(value = "SELECT * FROM \"WTT_PaymentTerm\" pt WHERE " +
           "(pt.\"isDeleted\" IS NULL OR TRIM(pt.\"isDeleted\") != 'true' OR UPPER(TRIM(pt.\"isDeleted\")) != 'TRUE') AND " +
           "(:id IS NULL OR pt.id = :id)",
           nativeQuery = true)
    List<PaymentTerm> findAllPaymentTerms(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(pt) > 0 THEN true ELSE false END FROM PaymentTerm pt WHERE pt.name = :name AND (:excludeId IS NULL OR pt.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    @Query(value = "SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM \"WTT_Project\" p WHERE " +
           "p.\"FK_WTT_PaymentTerm_ID\" = :paymentTermId AND " +
           "(p.\"isDeleted\" IS NULL OR TRIM(p.\"isDeleted\") != 'true' OR UPPER(TRIM(p.\"isDeleted\")) != 'TRUE')",
           nativeQuery = true)
    boolean isReferencedByProjects(@Param("paymentTermId") Long paymentTermId);
}
