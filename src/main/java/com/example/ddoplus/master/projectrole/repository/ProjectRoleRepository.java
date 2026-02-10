package com.example.ddoplus.master.projectrole.repository;

import com.example.ddoplus.master.projectrole.entity.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRoleRepository extends JpaRepository<ProjectRole, Long> {

    Optional<ProjectRole> findByName(String name);

    @Query("SELECT pr FROM ProjectRole pr WHERE (:id IS NULL OR pr.id = :id) ORDER BY pr.id DESC")
    List<ProjectRole> findByFilters(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(pr) > 0 THEN true ELSE false END FROM ProjectRole pr WHERE pr.name = :name AND (:excludeId IS NULL OR pr.id != :excludeId)")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);
}
