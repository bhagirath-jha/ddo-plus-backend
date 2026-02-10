package com.example.ddoplus.master.projectrole.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_ProjectRoles\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "isActive", length = 255)
    private String isActive;

    @Column(name = "sort")
    private Long sort;

    @Column(name = "createdById")
    private Long createdById;

    @Column(name = "updatedById")
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.isActive == null || this.isActive.trim().isEmpty()) {
            this.isActive = "true";
        }
    }
}
