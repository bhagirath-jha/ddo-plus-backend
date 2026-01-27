package com.example.ddo.businessunit.domain.repository;

import com.example.ddo.businessunit.domain.entity.BusinessUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, Long> {

    Optional<BusinessUnit> findByName(String name);

    @Query(value = "SELECT * FROM \"WTT_BusinessUnit\" bu WHERE " +
           "(bu.\"isDeleted\" IS NULL OR TRIM(bu.\"isDeleted\") != 'true' OR UPPER(TRIM(bu.\"isDeleted\")) != 'TRUE') AND " +
           "(:id IS NULL OR bu.id = :id)",
           nativeQuery = true)
    List<BusinessUnit> findActiveBusinessUnits(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(bu) > 0 THEN true ELSE false END FROM BusinessUnit bu WHERE bu.name = :name AND (:excludeId IS NULL OR bu.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    @Query(value = "SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM \"WTT_Project\" p WHERE " +
           "p.\"FK_WTT_BusinessUnit_ID\" = :businessUnitId AND " +
           "(p.\"isDeleted\" IS NULL OR TRIM(p.\"isDeleted\") != 'true' OR UPPER(TRIM(p.\"isDeleted\")) != 'TRUE')",
           nativeQuery = true)
    boolean isReferencedByProjects(@Param("businessUnitId") Long businessUnitId);
}
