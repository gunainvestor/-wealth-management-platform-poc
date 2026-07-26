package com.wealth.management.portfolio.repository;

import com.wealth.management.portfolio.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findByClientId(Long clientId);

    Optional<Portfolio> findByClientIdAndName(Long clientId, String name);

    @Query("SELECT p FROM Portfolio p WHERE p.clientId = ?1 ORDER BY p.updatedAt DESC")
    List<Portfolio> findByClientIdOrderByUpdatedDesc(Long clientId);

    long countByClientId(Long clientId);
}
