package com.example.ddo.projectmodule.domain.repository;

import com.example.ddo.projectmodule.domain.entity.SubProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubProjectRepository extends JpaRepository<SubProject, Long> {

    @Query(value = "SELECT * FROM \"WTT_SubProject\" sp WHERE " +
           "(:id IS NULL OR sp.id = :id) AND " +
           "(:projectId IS NULL OR sp.\"FK_WTT_Project_ID\" = :projectId) " +
           "ORDER BY sp.id DESC",
           nativeQuery = true)
    List<SubProject> findByFilters(@Param("id") Long id, @Param("projectId") Long projectId);
}
