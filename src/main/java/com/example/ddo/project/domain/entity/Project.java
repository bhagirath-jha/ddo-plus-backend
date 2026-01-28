package com.example.ddo.project.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_Project\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "purchaseOrder", unique = true, length = 255)
    private String purchaseOrder;

    @Column(name = "sowEndDate", length = 255)
    private String sowEndDate;

    @Column(name = "FK_WTT_Customer_ID", nullable = false)
    private Long fkWttCustomerId;

    @Column(name = "FK_WTT_BusinessUnit_ID", nullable = false)
    private Long fkWttBusinessUnitId;

    @Column(name = "locationCity", nullable = false, length = 255)
    private String locationCity;

    @Column(name = "locationCountry", nullable = false, length = 255)
    private String locationCountry;

    @Column(name = "POC_name", nullable = false, length = 255)
    private String pocName;

    @Column(name = "POC_email", nullable = false, length = 255)
    private String pocEmail;

    @Column(name = "projectType", nullable = false, length = 255)
    private String projectType;

    @Column(name = "FK_WTT_PaymentTerm_ID", nullable = false)
    private Long fkWttPaymentTermId;

    @Column(name = "FK_WTT_Currency_ID", nullable = false)
    private Long fkWttCurrencyId;

    @Column(name = "projectStatus", length = 255)
    private String projectStatus;

    @Column(name = "isActive")
    private Boolean isActive;

    /** Not stored in WTT_Project – table has no isDeleted column. Kept for in-memory use only. */
    @Transient
    private String isDeleted;

    @Column(name = "createdById")
    private Long createdById;

    @Column(name = "updatedById")
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "createdAt", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.projectStatus == null) {
            this.projectStatus = "Active";
        }
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.isDeleted == null || this.isDeleted.trim().isEmpty()) {
            this.isDeleted = "false";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        // Ensure defaults are maintained on update if needed
    }
}
