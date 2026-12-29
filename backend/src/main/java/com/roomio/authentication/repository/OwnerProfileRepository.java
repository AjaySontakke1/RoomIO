package com.roomio.authentication.repository;

import com.roomio.owner.entity.OwnerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerProfileRepository
        extends JpaRepository<OwnerProfile, Long> {
}
