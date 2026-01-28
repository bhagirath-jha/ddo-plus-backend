package com.example.ddo.businessunit.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_BusinessUnit\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "BU_Owner", length = 255)
    private String buOwner;

    @Column(name = "FK_WTT_Employee_ID")
    private Long fkWttEmployeeId;

    @Column(name = "FK_WTT_BU_Sponsor_Employee")
    private Long fkWttBuSponsorEmployee;

    @Column(name = "isActive")
    private Boolean isActive;

    /** Not stored in WTT_BusinessUnit – table has no isDeleted column. Kept for in-memory use only. */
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
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.isDeleted == null || this.isDeleted.trim().isEmpty()) {
            this.isDeleted = "false";
        }
    }
}
