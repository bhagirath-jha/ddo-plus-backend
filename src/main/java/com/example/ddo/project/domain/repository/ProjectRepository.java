package com.example.ddo.project.domain.repository;

import com.example.ddo.project.domain.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByName(String name);

    Optional<Project> findByPurchaseOrder(String purchaseOrder);

    @Query(value = "SELECT p.id, p.name, p.\"purchaseOrder\", p.\"sowEndDate\", " +
           "p.\"FK_WTT_Customer_ID\", p.\"FK_WTT_BusinessUnit_ID\", p.\"locationCity\", " +
           "p.\"locationCountry\", p.\"POC_name\", p.\"POC_email\", p.\"projectType\", " +
           "p.\"FK_WTT_PaymentTerm_ID\", p.\"FK_WTT_Currency_ID\", p.\"projectStatus\", " +
           "p.\"isActive\", p.\"isDeleted\", p.\"createdById\", p.\"updatedById\", p.\"createdAt\", p.\"updatedAt\" " +
           "FROM \"WTT_Project\" p WHERE " +
           "(p.\"isDeleted\" IS NULL OR TRIM(p.\"isDeleted\") != 'true' OR UPPER(TRIM(p.\"isDeleted\")) != 'TRUE') AND " +
           "(:id IS NULL OR p.id = :id) AND " +
           "(:projectStatus IS NULL OR p.\"projectStatus\" = :projectStatus) AND " +
           "(:customerId IS NULL OR p.\"FK_WTT_Customer_ID\" = :customerId) AND " +
           "(:businessUnitId IS NULL OR p.\"FK_WTT_BusinessUnit_ID\" = :businessUnitId)",
           nativeQuery = true)
    List<Project> findByFilters(
            @Param("id") Long id,
            @Param("projectStatus") String projectStatus,
            @Param("customerId") Long customerId,
            @Param("businessUnitId") Long businessUnitId
    );

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Project p WHERE p.name = :name AND (:excludeId IS NULL OR p.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Project p WHERE p.purchaseOrder = :purchaseOrder AND p.purchaseOrder IS NOT NULL AND (:excludeId IS NULL OR p.id != :excludeId)")
    boolean existsByPurchaseOrderExcludingId(@Param("purchaseOrder") String purchaseOrder, @Param("excludeId") Long excludeId);
}
