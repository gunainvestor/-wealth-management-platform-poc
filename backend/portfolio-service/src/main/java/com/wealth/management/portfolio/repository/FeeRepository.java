package com.wealth.management.portfolio.repository;

import com.wealth.management.portfolio.entity.Fee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeRepository extends JpaRepository<Fee, Long> {
    List<Fee> findByPortfolioId(Long portfolioId);

    List<Fee> findByPortfolioIdAndFeeType(Long portfolioId, Fee.FeeType feeType);
}
