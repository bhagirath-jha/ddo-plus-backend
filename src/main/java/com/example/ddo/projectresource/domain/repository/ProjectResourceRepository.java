package com.example.ddo.projectresource.domain.repository;

import com.example.ddo.projectresource.domain.entity.ProjectResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectResourceRepository extends JpaRepository<ProjectResource, Long> {

    @Query("SELECT p FROM ProjectResource p WHERE " +
           "(:id IS NULL OR p.id = :id) AND " +
           "(:projectId IS NULL OR p.fkWttProjectId = :projectId) AND " +
           "(:employeeId IS NULL OR p.fkWttEmployeeId = :employeeId) AND " +
           "(:isActive IS NULL OR p.isActive = :isActive) AND " +
           "(:subProjectId IS NULL OR p.fkWttSubProjectId = :subProjectId) " +
           "ORDER BY p.sort ASC, p.id DESC")
    List<ProjectResource> findByFilters(
            @Param("id") Long id,
            @Param("projectId") Long projectId,
            @Param("employeeId") Long employeeId,
            @Param("isActive") String isActive,
            @Param("subProjectId") Long subProjectId);
}
