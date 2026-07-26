package com.wealth.management.client.repository;

import com.wealth.management.client.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Goal entity.
 */
@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    
    List<Goal> findByClientId(Long clientId);
    
    List<Goal> findByClientIdAndType(Long clientId, Goal.GoalType type);
    
    List<Goal> findByOnTrackStatus(Goal.OnTrackStatus status);
}
