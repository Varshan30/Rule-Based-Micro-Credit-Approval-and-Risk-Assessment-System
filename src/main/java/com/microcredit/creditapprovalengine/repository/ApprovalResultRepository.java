package com.microcredit.creditapprovalengine.repository;

import com.microcredit.creditapprovalengine.entity.ApprovalResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApprovalResultRepository extends JpaRepository<ApprovalResult, Long> {

	Optional<ApprovalResult> findFirstByApplication_Id(Long applicationId);
}

