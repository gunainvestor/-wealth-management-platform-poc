package com.wealth.management.analytics.repository;

import com.wealth.management.analytics.entity.PortfolioSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    List<PortfolioSnapshot> findByPortfolioId(Long portfolioId);

    List<PortfolioSnapshot> findByPortfolioIdOrderBySnapshotDateDesc(Long portfolioId);

    List<PortfolioSnapshot> findByClientId(Long clientId);

    List<PortfolioSnapshot> findBySnapshotDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<PortfolioSnapshot> findByPortfolioIdAndSnapshotDateBetween(Long portfolioId, LocalDateTime startDate, LocalDateTime endDate);

    Optional<PortfolioSnapshot> findFirstByPortfolioIdOrderBySnapshotDateDesc(Long portfolioId);

    Optional<PortfolioSnapshot> findFirstByPortfolioIdOrderBySnapshotDateAsc(Long portfolioId);
}
