package com.wealth.management.advisor.service;

import com.wealth.management.advisor.dto.BookOfBusinessDTO;
import com.wealth.management.advisor.entity.BookOfBusiness;
import com.wealth.management.advisor.repository.AdvisorRepository;
import com.wealth.management.advisor.repository.BookOfBusinessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Book of Business management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookOfBusinessService {
    private final BookOfBusinessRepository bookOfBusinessRepository;
    private final AdvisorRepository advisorRepository;
    private final AdvisorService advisorService;

    /**
     * Create book of business relationship
     */
    public BookOfBusinessDTO createBookOfBusiness(BookOfBusinessDTO dto) {
        log.debug("Creating book of business for advisor: {}", dto.getAdvisorId());
        BookOfBusiness bob = dto.toEntity();
        bob.setAdvisor(advisorRepository.findById(dto.getAdvisorId())
                .orElseThrow(() -> new RuntimeException("Advisor not found: " + dto.getAdvisorId())));
        bob.setRelationshipStatus("ACTIVE");
        bob.setLastReviewDate(LocalDateTime.now());

        BookOfBusiness saved = bookOfBusinessRepository.save(bob);
        
        // Update advisor statistics
        advisorService.updateAdvisorStatistics(dto.getAdvisorId());
        
        log.info("Book of business created with ID: {}", saved.getId());
        return BookOfBusinessDTO.fromEntity(saved);
    }

    /**
     * Get book of business by ID
     */
    public BookOfBusinessDTO getBookOfBusinessById(Long id) {
        log.debug("Fetching book of business: {}", id);
        return bookOfBusinessRepository.findById(id)
                .map(BookOfBusinessDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("Book of business not found: " + id));
    }

    /**
     * Get all book of business for advisor
     */
    public List<BookOfBusinessDTO> getAdvisorBookOfBusiness(Long advisorId) {
        return bookOfBusinessRepository.findByAdvisorId(advisorId)
                .stream()
                .map(BookOfBusinessDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get all at-risk clients for advisor
     */
    public List<BookOfBusinessDTO> getAtRiskClients(Long advisorId) {
        return bookOfBusinessRepository.findByAdvisorIdAndRelationshipStatus(advisorId, "AT_RISK")
                .stream()
                .map(BookOfBusinessDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get book of business by client ID
     */
    public List<BookOfBusinessDTO> getClientBookOfBusiness(Long clientId) {
        return bookOfBusinessRepository.findByClientId(clientId)
                .stream()
                .map(BookOfBusinessDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update book of business
     */
    @CacheEvict(value = "bookOfBusiness", key = "#id")
    public BookOfBusinessDTO updateBookOfBusiness(Long id, BookOfBusinessDTO dto) {
        log.debug("Updating book of business: {}", id);
        BookOfBusiness bob = bookOfBusinessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book of business not found: " + id));

        if (dto.getPortfolioValue() != null) bob.setPortfolioValue(dto.getPortfolioValue());
        if (dto.getRelationshipStatus() != null) bob.setRelationshipStatus(dto.getRelationshipStatus());
        if (dto.getRiskProfile() != null) bob.setRiskProfile(dto.getRiskProfile());
        if (dto.getNotes() != null) bob.setNotes(dto.getNotes());
        bob.setLastReviewDate(LocalDateTime.now());

        BookOfBusiness updated = bookOfBusinessRepository.save(bob);
        
        // Update advisor statistics
        advisorService.updateAdvisorStatistics(bob.getAdvisor().getId());
        
        log.info("Book of business updated: {}", id);
        return BookOfBusinessDTO.fromEntity(updated);
    }

    /**
     * Delete book of business
     */
    @CacheEvict(value = "bookOfBusiness", key = "#id")
    public void deleteBookOfBusiness(Long id) {
        log.debug("Deleting book of business: {}", id);
        BookOfBusiness bob = bookOfBusinessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book of business not found: " + id));
        
        Long advisorId = bob.getAdvisor().getId();
        bookOfBusinessRepository.deleteById(id);
        
        // Update advisor statistics
        advisorService.updateAdvisorStatistics(advisorId);
        
        log.info("Book of business deleted: {}", id);
    }

    /**
     * Mark relationship as at-risk
     */
    public BookOfBusinessDTO markAsAtRisk(Long id, String reason) {
        log.warn("Marking book of business as at-risk: {}", id);
        BookOfBusiness bob = bookOfBusinessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book of business not found: " + id));
        bob.setRelationshipStatus("AT_RISK");
        bob.setNotes(reason);
        return BookOfBusinessDTO.fromEntity(bookOfBusinessRepository.save(bob));
    }

    /**
     * Resolve at-risk status
     */
    public BookOfBusinessDTO resolveAtRisk(Long id) {
        log.info("Resolving at-risk status for book of business: {}", id);
        BookOfBusiness bob = bookOfBusinessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book of business not found: " + id));
        bob.setRelationshipStatus("ACTIVE");
        return BookOfBusinessDTO.fromEntity(bookOfBusinessRepository.save(bob));
    }
}
