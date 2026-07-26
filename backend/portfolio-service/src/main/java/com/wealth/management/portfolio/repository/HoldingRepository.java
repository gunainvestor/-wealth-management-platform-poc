package com.wealth.management.portfolio.repository;

import com.wealth.management.portfolio.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findByPortfolioId(Long portfolioId);

    Optional<Holding> findByPortfolioIdAndSymbol(Long portfolioId, String symbol);

    @Query("SELECT h FROM Holding h WHERE h.portfolioId = ?1 ORDER BY h.currentValue DESC")
    List<Holding> findByPortfolioIdOrderByValueDesc(Long portfolioId);

    long countByPortfolioId(Long portfolioId);
}
