package com.microcredit.creditapprovalengine.repository;

import com.microcredit.creditapprovalengine.entity.ApplicantFinancials;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicantFinancialsRepository extends JpaRepository<ApplicantFinancials, Long> {

	Optional<ApplicantFinancials> findFirstByUser_Id(Long userId);
}

