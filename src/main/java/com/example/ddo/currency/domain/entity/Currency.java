package com.example.ddo.currency.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_Currency\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "symbol", length = 10)
    private String symbol;

    @Column(name = "INR_Equivalent", nullable = false, precision = 19, scale = 4)
    private BigDecimal inrEquivalent;

    @Column(name = "isActive", length = 255)
    private String isActive;

    /** Not stored in WTT_Currency – table has no isDeleted column. Kept for in-memory use only. */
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
        if (this.isActive == null || this.isActive.trim().isEmpty()) {
            this.isActive = "true";
        }
        if (this.isDeleted == null || this.isDeleted.trim().isEmpty()) {
            this.isDeleted = "false";
        }
    }
}
