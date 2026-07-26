package com.wealth.management.advisor.repository;

import com.wealth.management.advisor.entity.NextBestAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NextBestActionRepository extends JpaRepository<NextBestAction, Long> {
    List<NextBestAction> findByAdvisorId(Long advisorId);

    List<NextBestAction> findByAdvisorIdAndStatus(Long advisorId, String status);

    List<NextBestAction> findByAdvisorIdAndPriority(Long advisorId, String priority);

    List<NextBestAction> findByClientId(Long clientId);

    List<NextBestAction> findByAdvisorIdOrderByPriorityAscCreatedAtDesc(Long advisorId);

    long countByAdvisorIdAndStatus(Long advisorId, String status);
}
