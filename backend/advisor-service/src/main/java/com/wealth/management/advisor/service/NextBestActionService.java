package com.wealth.management.advisor.service;

import com.wealth.management.advisor.dto.NextBestActionDTO;
import com.wealth.management.advisor.entity.NextBestAction;
import com.wealth.management.advisor.repository.AdvisorRepository;
import com.wealth.management.advisor.repository.NextBestActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Next Best Action prioritization and management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NextBestActionService {
    private final NextBestActionRepository nextBestActionRepository;
    private final AdvisorRepository advisorRepository;

    /**
     * Create next best action
     */
    public NextBestActionDTO createAction(NextBestActionDTO dto) {
        log.debug("Creating next best action for client: {}", dto.getClientId());
        NextBestAction action = dto.toEntity();
        action.setAdvisor(advisorRepository.findById(dto.getAdvisorId())
                .orElseThrow(() -> new RuntimeException("Advisor not found: " + dto.getAdvisorId())));
        action.setStatus("PENDING");
        if (action.getTargetDate() == null) {
            action.setTargetDate(LocalDateTime.now().plusDays(7)); // Default: 7 days
        }

        NextBestAction saved = nextBestActionRepository.save(action);
        log.info("Next best action created with ID: {}", saved.getId());
        return NextBestActionDTO.fromEntity(saved);
    }

    /**
     * Get action by ID
     */
    public NextBestActionDTO getActionById(Long id) {
        log.debug("Fetching next best action: {}", id);
        return nextBestActionRepository.findById(id)
                .map(NextBestActionDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("Next best action not found: " + id));
    }

    /**
     * Get all pending actions for advisor (prioritized by CRITICAL > HIGH > MEDIUM > LOW, then by creation date)
     */
    public List<NextBestActionDTO> getAdvisorActions(Long advisorId) {
        return nextBestActionRepository.findByAdvisorIdOrderByPriorityAscCreatedAtDesc(advisorId)
                .stream()
                .map(NextBestActionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get pending actions for advisor
     */
    public List<NextBestActionDTO> getPendingActions(Long advisorId) {
        return nextBestActionRepository.findByAdvisorIdAndStatus(advisorId, "PENDING")
                .stream()
                .map(NextBestActionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get critical actions (highest priority)
     */
    public List<NextBestActionDTO> getCriticalActions(Long advisorId) {
        return nextBestActionRepository.findByAdvisorIdAndPriority(advisorId, "CRITICAL")
                .stream()
                .map(NextBestActionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get actions for specific client
     */
    public List<NextBestActionDTO> getClientActions(Long clientId) {
        return nextBestActionRepository.findByClientId(clientId)
                .stream()
                .map(NextBestActionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update action
     */
    @CacheEvict(value = "nextBestActions", key = "#id")
    public NextBestActionDTO updateAction(Long id, NextBestActionDTO dto) {
        log.debug("Updating next best action: {}", id);
        NextBestAction action = nextBestActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Next best action not found: " + id));

        if (dto.getDescription() != null) action.setDescription(dto.getDescription());
        if (dto.getPriority() != null) action.setPriority(dto.getPriority());
        if (dto.getStatus() != null) action.setStatus(dto.getStatus());
        if (dto.getRecommendedAction() != null) action.setRecommendedAction(dto.getRecommendedAction());
        if (dto.getTargetDate() != null) action.setTargetDate(dto.getTargetDate());

        NextBestAction updated = nextBestActionRepository.save(action);
        log.info("Next best action updated: {}", id);
        return NextBestActionDTO.fromEntity(updated);
    }

    /**
     * Mark action as in progress
     */
    public NextBestActionDTO markInProgress(Long id) {
        log.info("Marking action as in progress: {}", id);
        NextBestAction action = nextBestActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Next best action not found: " + id));
        action.setStatus("IN_PROGRESS");
        return NextBestActionDTO.fromEntity(nextBestActionRepository.save(action));
    }

    /**
     * Mark action as completed
     */
    public NextBestActionDTO completeAction(Long id) {
        log.info("Marking action as completed: {}", id);
        NextBestAction action = nextBestActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Next best action not found: " + id));
        action.setStatus("COMPLETED");
        action.setCompletedDate(LocalDateTime.now());
        return NextBestActionDTO.fromEntity(nextBestActionRepository.save(action));
    }

    /**
     * Create client at-risk action
     */
    public NextBestActionDTO createAtRiskAlert(Long advisorId, Long clientId, Long portfolioId, String reason) {
        log.warn("Creating at-risk alert for client: {}", clientId);
        NextBestActionDTO dto = new NextBestActionDTO();
        dto.setAdvisorId(advisorId);
        dto.setClientId(clientId);
        dto.setPortfolioId(portfolioId);
        dto.setActionType("CLIENT_AT_RISK");
        dto.setDescription(reason);
        dto.setPriority("CRITICAL");
        dto.setStatus("PENDING");
        dto.setRecommendedAction("Contact client to discuss portfolio and goals");
        dto.setTargetDate(LocalDateTime.now().plusDays(1)); // Next business day

        return createAction(dto);
    }

    /**
     * Create goal off-track action
     */
    public NextBestActionDTO createGoalOffTrackAction(Long advisorId, Long clientId, Long portfolioId, String goalName) {
        log.warn("Creating goal off-track alert for client: {}", clientId);
        NextBestActionDTO dto = new NextBestActionDTO();
        dto.setAdvisorId(advisorId);
        dto.setClientId(clientId);
        dto.setPortfolioId(portfolioId);
        dto.setActionType("GOAL_OFF_TRACK");
        dto.setDescription("Goal '" + goalName + "' is off track");
        dto.setPriority("HIGH");
        dto.setStatus("PENDING");
        dto.setRecommendedAction("Review goal progress and adjust investment strategy");
        dto.setTargetDate(LocalDateTime.now().plusDays(3));

        return createAction(dto);
    }

    /**
     * Create portfolio drift action
     */
    public NextBestActionDTO createDriftAction(Long advisorId, Long clientId, Long portfolioId, String assetClass, double driftPct) {
        log.debug("Creating portfolio drift action for client: {}", clientId);
        NextBestActionDTO dto = new NextBestActionDTO();
        dto.setAdvisorId(advisorId);
        dto.setClientId(clientId);
        dto.setPortfolioId(portfolioId);
        dto.setActionType("PORTFOLIO_DRIFT");
        dto.setDescription(assetClass + " allocation drifted by " + String.format("%.2f", driftPct) + "%");
        dto.setPriority(driftPct > 10 ? "HIGH" : "MEDIUM");
        dto.setStatus("PENDING");
        dto.setRecommendedAction("Rebalance portfolio to target allocation");
        dto.setTargetDate(LocalDateTime.now().plusDays(5));

        return createAction(dto);
    }

    /**
     * Delete action
     */
    @CacheEvict(value = "nextBestActions", key = "#id")
    public void deleteAction(Long id) {
        log.debug("Deleting next best action: {}", id);
        nextBestActionRepository.deleteById(id);
        log.info("Next best action deleted: {}", id);
    }
}
