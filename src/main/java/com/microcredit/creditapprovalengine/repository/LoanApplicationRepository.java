package com.microcredit.creditapprovalengine.repository;

import com.microcredit.creditapprovalengine.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

	Optional<LoanApplication> findFirstByUser_Id(Long userId);
}

