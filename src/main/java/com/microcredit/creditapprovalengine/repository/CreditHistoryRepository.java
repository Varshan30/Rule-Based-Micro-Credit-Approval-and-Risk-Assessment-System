package com.microcredit.creditapprovalengine.repository;

import com.microcredit.creditapprovalengine.entity.CreditHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CreditHistoryRepository extends JpaRepository<CreditHistory, Long> {

	Optional<CreditHistory> findFirstByUser_Id(Long userId);
}

