package com.wealth.management.portfolio.repository;

import com.wealth.management.portfolio.entity.RebalanceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RebalanceAlertRepository extends JpaRepository<RebalanceAlert, Long> {
    List<RebalanceAlert> findByPortfolioId(Long portfolioId);

    List<RebalanceAlert> findByPortfolioIdAndStatus(Long portfolioId, String status);

    List<RebalanceAlert> findByPortfolioIdAndSeverity(Long portfolioId, String severity);
}
