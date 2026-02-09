package com.example.ddo.projectmodule.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_SubProject\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "projectModule", length = 255)
    private String projectModule;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "FK_WTT_Project_ID")
    private Long fkWttProjectId;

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
}
