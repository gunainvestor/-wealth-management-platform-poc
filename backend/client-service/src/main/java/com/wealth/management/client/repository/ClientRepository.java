package com.wealth.management.client.repository;

import com.wealth.management.client.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Client entity with custom queries.
 */
@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    
    Optional<Client> findByEmail(String email);
    
    List<Client> findByAdvisorId(Long advisorId);
    
    List<Client> findByHouseholdId(Long householdId);
    
    List<Client> findByRiskProfile(Client.RiskProfile riskProfile);
    
    @Query("SELECT c FROM Client c WHERE c.status = 'ACTIVE'")
    List<Client> findAllActive();
    
    @Query("SELECT COUNT(c) FROM Client c WHERE c.advisorId = ?1")
    long countByAdvisorId(Long advisorId);
}
