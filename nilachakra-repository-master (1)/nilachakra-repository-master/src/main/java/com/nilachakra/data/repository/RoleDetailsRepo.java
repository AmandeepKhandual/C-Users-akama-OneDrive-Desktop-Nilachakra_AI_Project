package com.nilachakra.data.repository;

import com.nilachakra.data.entity.RoleDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleDetailsRepo extends JpaRepository<RoleDetails, Long> {
    Optional<RoleDetails> findByRoleName(String userName);
}
