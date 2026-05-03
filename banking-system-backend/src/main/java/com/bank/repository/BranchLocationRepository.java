package com.bank.repository;

import com.bank.model.BranchLocation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchLocationRepository extends JpaRepository<BranchLocation, Long> {

    Optional<BranchLocation> findByBranchCode(String branchCode);

    Optional<BranchLocation> findByIfscCode(String ifscCode);
}
