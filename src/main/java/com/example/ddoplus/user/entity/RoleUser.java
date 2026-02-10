package com.example.ddoplus.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "\"rolesUsers\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(RoleUser.RoleUserPK.class)
public class RoleUser {

    @Id
    @Column(name = "userId", nullable = false)
    private Long userId;

    @Id
    @Column(name = "roleName", nullable = false, length = 255)
    private String roleName;

    @Column(name = "default")
    private Boolean isDefault;

    @CreationTimestamp
    @Column(name = "createdAt", nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt", nullable = false)
    private OffsetDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class RoleUserPK implements java.io.Serializable {
        private Long userId;
        private String roleName;
    }
}
