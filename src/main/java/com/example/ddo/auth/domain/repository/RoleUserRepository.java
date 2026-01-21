package com.example.ddo.auth.domain.repository;

import com.example.ddo.auth.domain.entity.RoleUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleUserRepository extends JpaRepository<RoleUser, RoleUser.RoleUserPK> {
    
    /**
     * Find all roles for a specific user by userId
     */
    List<RoleUser> findByUserId(Long userId);
    
    /**
     * Find all roles for a specific user, ordered by roleName
     */
    List<RoleUser> findByUserIdOrderByRoleName(Long userId);
}
