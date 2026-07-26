package com.wealth.management.client.service;

import com.wealth.management.client.dto.GoalDTO;
import com.wealth.management.client.entity.Goal;
import com.wealth.management.client.repository.GoalRepository;
import com.wealth.management.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Goal Service - Handles all business logic for financial goals.
 * Computes on-track status and tracks progress towards goals.
 */
@Slf4j
@Service
@Transactional
public class GoalService {

    @Autowired
    private GoalRepository goalRepository;

    /**
     * Create a new goal for a client.
     */
    public GoalDTO createGoal(GoalDTO goalDTO) {
        log.info("Creating goal '{}' for client: {}", goalDTO.getName(), goalDTO.getClientId());
        
        Goal goal = Goal.builder()
                .clientId(goalDTO.getClientId())
                .type(Goal.GoalType.valueOf(goalDTO.getType()))
                .name(goalDTO.getName())
                .description(goalDTO.getDescription())
                .targetAmount(goalDTO.getTargetAmount())
                .targetDate(goalDTO.getTargetDate())
                .currentAmount(goalDTO.getCurrentAmount())
                .monthlyContribution(goalDTO.getMonthlyContribution())
                .build();

        // Calculate initial on-track status
        goal.setOnTrackStatus(calculateOnTrackStatus(goal));
        goal = goalRepository.save(goal);
        
        log.info("Goal created successfully with ID: {}", goal.getId());
        return GoalDTO.fromEntity(goal);
    }

    /**
     * Get goal by ID.
     */
    public GoalDTO getGoalById(Long id) {
        log.debug("Fetching goal with ID: {}", id);
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with ID: " + id));
        return GoalDTO.fromEntity(goal);
    }

    /**
     * Get all goals for a client.
     */
    public List<GoalDTO> getGoalsByClient(Long clientId) {
        log.debug("Fetching goals for client: {}", clientId);
        return goalRepository.findByClientId(clientId).stream()
                .map(GoalDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update a goal.
     */
    public GoalDTO updateGoal(Long id, GoalDTO goalDTO) {
        log.info("Updating goal with ID: {}", id);
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with ID: " + id));

        goal.setName(goalDTO.getName());
        goal.setDescription(goalDTO.getDescription());
        goal.setTargetAmount(goalDTO.getTargetAmount());
        goal.setTargetDate(goalDTO.getTargetDate());
        goal.setCurrentAmount(goalDTO.getCurrentAmount());
        goal.setMonthlyContribution(goalDTO.getMonthlyContribution());

        // Recalculate on-track status
        goal.setOnTrackStatus(calculateOnTrackStatus(goal));
        goal = goalRepository.save(goal);
        
        log.info("Goal updated successfully with ID: {}", id);
        return GoalDTO.fromEntity(goal);
    }

    /**
     * Delete a goal.
     */
    public void deleteGoal(Long id) {
        log.info("Deleting goal with ID: {}", id);
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with ID: " + id));
        
        goalRepository.delete(goal);
        log.info("Goal deleted successfully with ID: {}", id);
    }

    /**
     * Calculate on-track status based on current progress and monthly contribution.
     * Determines if goal is achievable by target date.
     */
    private Goal.OnTrackStatus calculateOnTrackStatus(Goal goal) {
        LocalDate today = LocalDate.now();
        long monthsRemaining = java.time.temporal.ChronoUnit.MONTHS.between(today, goal.getTargetDate());
        
        if (monthsRemaining <= 0) {
            // Goal deadline has passed
            if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
                return Goal.OnTrackStatus.ON_TRACK;
            } else {
                return Goal.OnTrackStatus.OFF_TRACK;
            }
        }

        // Calculate needed monthly contribution to reach target
        java.math.BigDecimal amountNeeded = goal.getTargetAmount().subtract(goal.getCurrentAmount());
        java.math.BigDecimal neededMonthlyContribution = amountNeeded.divide(
                new java.math.BigDecimal(monthsRemaining),
                2,
                java.math.RoundingMode.HALF_UP
        );

        if (goal.getMonthlyContribution().compareTo(neededMonthlyContribution) >= 0) {
            return Goal.OnTrackStatus.ON_TRACK;
        } else if (goal.getMonthlyContribution().compareTo(neededMonthlyContribution.multiply(java.math.BigDecimal.valueOf(0.8))) >= 0) {
            return Goal.OnTrackStatus.AT_RISK;
        } else {
            return Goal.OnTrackStatus.OFF_TRACK;
        }
    }

    /**
     * Get off-track goals across all clients (for advisor alerts).
     */
    public List<GoalDTO> getOffTrackGoals() {
        return goalRepository.findByOnTrackStatus(Goal.OnTrackStatus.OFF_TRACK).stream()
                .map(GoalDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get at-risk goals across all clients.
     */
    public List<GoalDTO> getAtRiskGoals() {
        return goalRepository.findByOnTrackStatus(Goal.OnTrackStatus.AT_RISK).stream()
                .map(GoalDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
