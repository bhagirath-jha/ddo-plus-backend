package com.example.ddo.projectresource.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_ProjectResources\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResource {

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

    @Column(name = "\"isActive\"", length = 255)
    private String isActive;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "\"FK_WTT_ProjectResources_ID\"")
    private Long fkWttProjectResourcesId;

    @Column(name = "resource", length = 255)
    private String resource;

    @Column(name = "\"FK_WTT_ProjectRoles_ID\"")
    private Long fkWttProjectRolesId;

    @Column(name = "\"FK_RM_ID\"")
    private Long fkRmId;

    @Column(name = "\"FK_requestedBy\"")
    private Long fkRequestedBy;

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
        if (this.isActive == null || this.isActive.trim().isEmpty()) {
            this.isActive = "true";
        }
        if (this.resource == null || this.resource.trim().isEmpty()) {
            this.resource = "true";
        }
    }
}
