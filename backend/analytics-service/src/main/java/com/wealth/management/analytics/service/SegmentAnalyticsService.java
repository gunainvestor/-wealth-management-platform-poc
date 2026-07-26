package com.wealth.management.analytics.service;

import com.wealth.management.analytics.dto.ClientSegmentDTO;
import com.wealth.management.analytics.entity.ClientSegment;
import com.wealth.management.analytics.repository.ClientSegmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for client segmentation analytics
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SegmentAnalyticsService {
    private final ClientSegmentRepository clientSegmentRepository;

    /**
     * Create client segment
     */
    public ClientSegmentDTO createSegment(ClientSegmentDTO dto) {
        log.debug("Creating client segment: {}", dto.getSegmentName());
        ClientSegment segment = dto.toEntity();
        ClientSegment saved = clientSegmentRepository.save(segment);
        log.info("Client segment created with ID: {}", saved.getId());
        return ClientSegmentDTO.fromEntity(saved);
    }

    /**
     * Get segment by ID (cached)
     */
    @Cacheable(value = "clientSegments", key = "#id")
    public ClientSegmentDTO getSegmentById(Long id) {
        log.debug("Fetching client segment: {}", id);
        return clientSegmentRepository.findById(id)
                .map(ClientSegmentDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("Client segment not found: " + id));
    }

    /**
     * Get segment by name (cached)
     */
    @Cacheable(value = "clientSegments", key = "#name")
    public ClientSegmentDTO getSegmentByName(String name) {
        log.debug("Fetching client segment by name: {}", name);
        return clientSegmentRepository.findBySegmentName(name)
                .map(ClientSegmentDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("Client segment not found: " + name));
    }

    /**
     * Get all segments
     */
    public List<ClientSegmentDTO> getAllSegments() {
        return clientSegmentRepository.findAll()
                .stream()
                .map(ClientSegmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get segments by risk profile
     */
    public List<ClientSegmentDTO> getSegmentsByRiskProfile(String riskProfile) {
        return clientSegmentRepository.findByDominantRiskProfile(riskProfile)
                .stream()
                .map(ClientSegmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get segments by strategy
     */
    public List<ClientSegmentDTO> getSegmentsByStrategy(String strategy) {
        return clientSegmentRepository.findByPrimaryStrategy(strategy)
                .stream()
                .map(ClientSegmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get segments ranked by AUM
     */
    public List<ClientSegmentDTO> getSegmentsByAUM() {
        return clientSegmentRepository.findAllOrderByTotalAUMDesc()
                .stream()
                .map(ClientSegmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get segments ranked by client count
     */
    public List<ClientSegmentDTO> getSegmentsByClientCount() {
        return clientSegmentRepository.findAllOrderByClientCountDesc()
                .stream()
                .map(ClientSegmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update segment
     */
    @CacheEvict(value = "clientSegments", key = "#id")
    public ClientSegmentDTO updateSegment(Long id, ClientSegmentDTO dto) {
        log.debug("Updating client segment: {}", id);
        ClientSegment segment = clientSegmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client segment not found: " + id));

        if (dto.getDescription() != null) segment.setDescription(dto.getDescription());
        if (dto.getClientCount() != null) segment.setClientCount(dto.getClientCount());
        if (dto.getTotalAUM() != null) segment.setTotalAUM(dto.getTotalAUM());
        if (dto.getAvgPortfolioValue() != null) segment.setAvgPortfolioValue(dto.getAvgPortfolioValue());
        if (dto.getAvgReturn() != null) segment.setAvgReturn(dto.getAvgReturn());
        if (dto.getDominantRiskProfile() != null) segment.setDominantRiskProfile(dto.getDominantRiskProfile());
        if (dto.getPrimaryStrategy() != null) segment.setPrimaryStrategy(dto.getPrimaryStrategy());

        ClientSegment updated = clientSegmentRepository.save(segment);
        log.info("Client segment updated: {}", id);
        return ClientSegmentDTO.fromEntity(updated);
    }

    /**
     * Delete segment
     */
    @CacheEvict(value = "clientSegments", key = "#id")
    public void deleteSegment(Long id) {
        log.debug("Deleting client segment: {}", id);
        clientSegmentRepository.deleteById(id);
        log.info("Client segment deleted: {}", id);
    }

    /**
     * Get high-net-worth segment (typically AUM > $1M)
     */
    public ClientSegmentDTO getHighNetWorthSegment() {
        try {
            return getSegmentByName("High Net Worth");
        } catch (RuntimeException e) {
            log.warn("High Net Worth segment not found");
            return null;
        }
    }

    /**
     * Get mass affluent segment (typically $250K - $1M AUM)
     */
    public ClientSegmentDTO getMassAfluentSegment() {
        try {
            return getSegmentByName("Mass Affluent");
        } catch (RuntimeException e) {
            log.warn("Mass Affluent segment not found");
            return null;
        }
    }
}
