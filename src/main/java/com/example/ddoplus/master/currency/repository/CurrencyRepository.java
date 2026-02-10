package com.example.ddoplus.master.currency.repository;

import com.example.ddoplus.master.currency.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    Optional<Currency> findByName(String name);

    @Query(value = "SELECT * FROM \"WTT_Currency\" c WHERE (:id IS NULL OR c.id = :id)",
           nativeQuery = true)
    List<Currency> findActiveCurrencies(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Currency c WHERE c.name = :name AND (:excludeId IS NULL OR c.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    @Query(value = "SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM \"WTT_Project\" p WHERE p.\"FK_WTT_Currency_ID\" = :currencyId",
           nativeQuery = true)
    boolean isReferencedByProjects(@Param("currencyId") Long currencyId);
}
