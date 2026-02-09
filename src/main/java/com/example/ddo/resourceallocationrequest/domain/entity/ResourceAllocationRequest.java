package com.example.ddo.resourceallocationrequest.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_ResourceAllocationRequest\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceAllocationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "\"FK_WTT_Project_ID\"")
    private Long fkWttProjectId;

    @Column(name = "\"FK_WTT_Employee_ID\"")
    private Long fkWttEmployeeId;

    @Column(name = "\"startDate\"")
    private OffsetDateTime startDate;

    @Column(name = "\"endDate\"")
    private OffsetDateTime endDate;

    @Column(name = "\"allocPercent\"")
    private Long allocPercent;

    @Column(name = "\"requestStatus\"", length = 255)
    private String requestStatus;

    @Column(name = "\"RequestStatusComment\"", columnDefinition = "text")
    private String requestStatusComment;

    @Column(name = "\"requestedTo\"")
    private Long requestedTo;

    @Column(name = "\"FK_WTT_ResourceAllocationRequest_ID\"")
    private Long fkWttResourceAllocationRequestId;

    @Column(name = "resource", length = 255)
    private String resource;

    @Column(name = "\"FK_WTT_ProjectRoles_ID\"")
    private Long fkWttProjectRolesId;

    @Column(name = "\"FK_RM_ID\"")
    private Long fkRmId;

    @Column(name = "\"FK_RequestedBy\"")
    private Long fkRequestedBy;

    @Column(name = "st_date", length = 255)
    private String stDate;

    @Column(name = "\"sendAllocationEmail\"", length = 255)
    private String sendAllocationEmail;

    @Column(name = "\"FK_WTT_SubProject_ID\"")
    private Long fkWttSubProjectId;

    @Column(name = "sort")
    private Long sort;

    @Column(name = "\"createdById\"")
    private Long createdById;

    @Column(name = "\"updatedById\"")
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "\"createdAt\"", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "\"updatedAt\"")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.requestStatus == null || this.requestStatus.trim().isEmpty()) {
            this.requestStatus = "Pending";
        }
        if (this.resource == null || this.resource.trim().isEmpty()) {
            this.resource = "true";
        }
        if (this.sendAllocationEmail == null || this.sendAllocationEmail.trim().isEmpty()) {
            this.sendAllocationEmail = "Yes";
        }
    }
}
