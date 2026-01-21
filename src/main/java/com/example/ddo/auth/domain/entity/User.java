package com.example.ddo.auth.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 255)
    private String nickname;

    @Column(length = 255)
    private String phone;

    @Column(name = "appLang", length = 255)
    private String appLang;

    @Column(name = "resetToken", unique = true, length = 255)
    private String resetToken;

    @Column(name = "systemSettings", columnDefinition = "json")
    private String systemSettings;

    @Column
    private Long sort;

    @Column(name = "createdById")
    private Long createdById;

    @Column(name = "updatedById")
    private Long updatedById;

    @Column(name = "FK_User_ID")
    private Long fkUserId;

    @CreationTimestamp
    @Column(name = "createdAt", nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt", nullable = false)
    private OffsetDateTime updatedAt;
}
