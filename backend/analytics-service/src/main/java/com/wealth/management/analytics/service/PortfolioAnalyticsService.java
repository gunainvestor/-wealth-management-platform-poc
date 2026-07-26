package com.wealth.management.analytics.service;

import com.wealth.management.analytics.dto.PortfolioSnapshotDTO;
import com.wealth.management.analytics.entity.PortfolioSnapshot;
import com.wealth.management.analytics.repository.PortfolioSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for portfolio analytics and historical tracking
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PortfolioAnalyticsService {
    private final PortfolioSnapshotRepository portfolioSnapshotRepository;

    /**
     * Create portfolio snapshot
     */
    public PortfolioSnapshotDTO createSnapshot(PortfolioSnapshotDTO dto) {
        log.debug("Creating portfolio snapshot for portfolio: {}", dto.getPortfolioId());
        PortfolioSnapshot snapshot = dto.toEntity();
        PortfolioSnapshot saved = portfolioSnapshotRepository.save(snapshot);
        log.info("Portfolio snapshot created with ID: {}", saved.getId());
        return PortfolioSnapshotDTO.fromEntity(saved);
    }

    /**
     * Get latest portfolio snapshot (cached)
     */
    @Cacheable(value = "portfolioSnapshots", key = "#portfolioId")
    public PortfolioSnapshotDTO getLatestSnapshot(Long portfolioId) {
        log.debug("Fetching latest snapshot for portfolio: {}", portfolioId);
        return portfolioSnapshotRepository.findFirstByPortfolioIdOrderBySnapshotDateDesc(portfolioId)
                .map(PortfolioSnapshotDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("No snapshots found for portfolio: " + portfolioId));
    }

    /**
     * Get first snapshot (for gain/loss calculation baseline)
     */
    public PortfolioSnapshotDTO getBaselineSnapshot(Long portfolioId) {
        log.debug("Fetching baseline snapshot for portfolio: {}", portfolioId);
        return portfolioSnapshotRepository.findFirstByPortfolioIdOrderBySnapshotDateAsc(portfolioId)
                .map(PortfolioSnapshotDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("No snapshots found for portfolio: " + portfolioId));
    }

    /**
     * Get all snapshots for portfolio
     */
    public List<PortfolioSnapshotDTO> getPortfolioSnapshots(Long portfolioId) {
        return portfolioSnapshotRepository.findByPortfolioIdOrderBySnapshotDateDesc(portfolioId)
                .stream()
                .map(PortfolioSnapshotDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get snapshots for date range
     */
    public List<PortfolioSnapshotDTO> getSnapshotsByDateRange(Long portfolioId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Fetching snapshots for portfolio {} between {} and {}", portfolioId, startDate, endDate);
        return portfolioSnapshotRepository.findByPortfolioIdAndSnapshotDateBetween(portfolioId, startDate, endDate)
                .stream()
                .map(PortfolioSnapshotDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get all client snapshots
     */
    public List<PortfolioSnapshotDTO> getClientSnapshots(Long clientId) {
        return portfolioSnapshotRepository.findByClientId(clientId)
                .stream()
                .map(PortfolioSnapshotDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get snapshots by date
     */
    public List<PortfolioSnapshotDTO> getSnapshotsByDate(LocalDateTime startDate, LocalDateTime endDate) {
        return portfolioSnapshotRepository.findBySnapshotDateBetween(startDate, endDate)
                .stream()
                .map(PortfolioSnapshotDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Delete snapshot
     */
    public void deleteSnapshot(Long id) {
        log.debug("Deleting snapshot: {}", id);
        portfolioSnapshotRepository.deleteById(id);
        log.info("Snapshot deleted: {}", id);
    }
}
