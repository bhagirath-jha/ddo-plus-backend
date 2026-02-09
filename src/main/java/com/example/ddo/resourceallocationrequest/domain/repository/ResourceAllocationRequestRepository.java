package com.example.ddo.resourceallocationrequest.domain.repository;

import com.example.ddo.resourceallocationrequest.domain.entity.ResourceAllocationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceAllocationRequestRepository extends JpaRepository<ResourceAllocationRequest, Long> {

    @Query("SELECT r FROM ResourceAllocationRequest r WHERE " +
           "(:id IS NULL OR r.id = :id) AND " +
           "(:projectId IS NULL OR r.fkWttProjectId = :projectId) AND " +
           "(:employeeId IS NULL OR r.fkWttEmployeeId = :employeeId) AND " +
           "(:requestStatus IS NULL OR r.requestStatus = :requestStatus) " +
           "ORDER BY r.id DESC")
    List<ResourceAllocationRequest> findByFilters(
            @Param("id") Long id,
            @Param("projectId") Long projectId,
            @Param("employeeId") Long employeeId,
            @Param("requestStatus") String requestStatus);
}
