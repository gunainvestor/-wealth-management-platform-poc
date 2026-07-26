package com.wealth.management.advisor.service;

import com.wealth.management.advisor.dto.AdvisorDTO;
import com.wealth.management.advisor.entity.Advisor;
import com.wealth.management.advisor.repository.AdvisorRepository;
import com.wealth.management.advisor.repository.BookOfBusinessRepository;
import com.wealth.management.advisor.repository.NextBestActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for advisor management and book of business operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdvisorService {
    private final AdvisorRepository advisorRepository;
    private final BookOfBusinessRepository bookOfBusinessRepository;
    private final NextBestActionRepository nextBestActionRepository;

    /**
     * Create new advisor
     */
    public AdvisorDTO createAdvisor(AdvisorDTO dto) {
        log.debug("Creating advisor: {}", dto.getEmail());
        Advisor advisor = dto.toEntity();
        advisor.setStatus("ACTIVE");
        Advisor saved = advisorRepository.save(advisor);
        log.info("Advisor created with ID: {}", saved.getId());
        return AdvisorDTO.fromEntity(saved);
    }

    /**
     * Get advisor by ID (cached)
     */
    @Cacheable(value = "advisors", key = "#id")
    public AdvisorDTO getAdvisorById(Long id) {
        log.debug("Fetching advisor: {}", id);
        return advisorRepository.findById(id)
                .map(AdvisorDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("Advisor not found: " + id));
    }

    /**
     * Get all active advisors
     */
    public List<AdvisorDTO> getActiveAdvisors() {
        return advisorRepository.findByStatus("ACTIVE")
                .stream()
                .map(AdvisorDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get all advisors sorted by AUM (descending)
     */
    public List<AdvisorDTO> getAdvisorsByAUM() {
        return advisorRepository.findByStatusOrderByAssetsUnderManagementDesc("ACTIVE")
                .stream()
                .map(AdvisorDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update advisor info
     */
    @CacheEvict(value = "advisors", key = "#id")
    public AdvisorDTO updateAdvisor(Long id, AdvisorDTO dto) {
        log.debug("Updating advisor: {}", id);
        Advisor advisor = advisorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Advisor not found: " + id));

        if (dto.getFirstName() != null) advisor.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) advisor.setLastName(dto.getLastName());
        if (dto.getSpecialization() != null) advisor.setSpecialization(dto.getSpecialization());
        if (dto.getStatus() != null) advisor.setStatus(dto.getStatus());

        Advisor updated = advisorRepository.save(advisor);
        log.info("Advisor updated: {}", id);
        return AdvisorDTO.fromEntity(updated);
    }

    /**
     * Delete advisor
     */
    @CacheEvict(value = "advisors", key = "#id")
    public void deleteAdvisor(Long id) {
        log.debug("Deleting advisor: {}", id);
        advisorRepository.deleteById(id);
        log.info("Advisor deleted: {}", id);
    }

    /**
     * Get advisor's total AUM (sum of all book of business portfolios)
     */
    public BigDecimal calculateAdvisorAUM(Long advisorId) {
        return bookOfBusinessRepository.findByAdvisorId(advisorId)
                .stream()
                .map(bobBusiness -> bobBusiness.getPortfolioValue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Update advisor's AUM statistics
     */
    public void updateAdvisorStatistics(Long advisorId) {
        Advisor advisor = advisorRepository.findById(advisorId)
                .orElseThrow(() -> new RuntimeException("Advisor not found: " + advisorId));

        BigDecimal totalAUM = calculateAdvisorAUM(advisorId);
        long clientCount = bookOfBusinessRepository.countByAdvisorId(advisorId);

        advisor.setAssetsUnderManagement(totalAUM);
        advisor.setClientCount((int) clientCount);
        advisorRepository.save(advisor);

        log.info("Advisor {} statistics updated: AUM={}, clients={}", advisorId, totalAUM, clientCount);
    }

    /**
     * Get count of at-risk clients for advisor
     */
    public long getAtRiskClientCount(Long advisorId) {
        return bookOfBusinessRepository.countByAdvisorIdAndRelationshipStatus(advisorId, "AT_RISK");
    }

    /**
     * Get count of pending actions for advisor
     */
    public long getPendingActionCount(Long advisorId) {
        return nextBestActionRepository.countByAdvisorIdAndStatus(advisorId, "PENDING");
    }
}
