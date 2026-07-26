package com.wealth.management.client.repository;

import com.wealth.management.client.entity.Household;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Household entity.
 */
@Repository
public interface HouseholdRepository extends JpaRepository<Household, Long> {
    
    List<Household> findByPrimaryAdvisorId(Long advisorId);
}
