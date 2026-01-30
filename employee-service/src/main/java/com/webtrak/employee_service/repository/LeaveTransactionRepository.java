package com.webtrak.employee_service.repository;

import com.webtrak.employee_service.entity.LeaveTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for LeaveTransaction entity
 */
@Repository
public interface LeaveTransactionRepository extends JpaRepository<LeaveTransaction, Long> {

    List<LeaveTransaction> findByUserId(Long userId);

    List<LeaveTransaction> findByRequestId(Long requestId);
}

