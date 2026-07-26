package com.wealth.management.analytics.repository;

import com.wealth.management.analytics.entity.PerformanceMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface PerformanceMetricsRepository extends JpaRepository<PerformanceMetrics, Long> {
    List<PerformanceMetrics> findByPortfolioId(Long portfolioId);

    List<PerformanceMetrics> findByPortfolioIdOrderByPeriodDesc(Long portfolioId);

    List<PerformanceMetrics> findByClientId(Long clientId);

    Optional<PerformanceMetrics> findByPortfolioIdAndPeriod(Long portfolioId, YearMonth period);

    List<PerformanceMetrics> findByPeriod(YearMonth period);

    List<PerformanceMetrics> findByPortfolioIdAndPeriodGreaterThanEqual(Long portfolioId, YearMonth period);
}
