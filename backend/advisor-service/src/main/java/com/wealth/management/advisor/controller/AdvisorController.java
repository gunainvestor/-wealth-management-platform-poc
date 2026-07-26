package com.wealth.management.advisor.controller;

import com.wealth.management.advisor.dto.AdvisorDTO;
import com.wealth.management.advisor.service.AdvisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Advisor management
 */
@RestController
@RequestMapping("/api/advisors")
@RequiredArgsConstructor
public class AdvisorController {
    private final AdvisorService advisorService;

    @PostMapping
    public ResponseEntity<AdvisorDTO> createAdvisor(@Valid @RequestBody AdvisorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(advisorService.createAdvisor(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdvisorDTO> getAdvisor(@PathVariable Long id) {
        return ResponseEntity.ok(advisorService.getAdvisorById(id));
    }

    @GetMapping
    public ResponseEntity<List<AdvisorDTO>> getActiveAdvisors() {
        return ResponseEntity.ok(advisorService.getActiveAdvisors());
    }

    @GetMapping("/by-aum")
    public ResponseEntity<List<AdvisorDTO>> getAdvisorsByAUM() {
        return ResponseEntity.ok(advisorService.getAdvisorsByAUM());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdvisorDTO> updateAdvisor(
            @PathVariable Long id,
            @Valid @RequestBody AdvisorDTO dto) {
        return ResponseEntity.ok(advisorService.updateAdvisor(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdvisor(@PathVariable Long id) {
        advisorService.deleteAdvisor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/aum")
    public ResponseEntity<?> getAdvisorAUM(@PathVariable Long id) {
        return ResponseEntity.ok(advisorService.calculateAdvisorAUM(id));
    }

    @PostMapping("/{id}/update-statistics")
    public ResponseEntity<Void> updateAdvisorStatistics(@PathVariable Long id) {
        advisorService.updateAdvisorStatistics(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/at-risk-count")
    public ResponseEntity<?> getAtRiskClientCount(@PathVariable Long id) {
        return ResponseEntity.ok(advisorService.getAtRiskClientCount(id));
    }

    @GetMapping("/{id}/pending-actions-count")
    public ResponseEntity<?> getPendingActionCount(@PathVariable Long id) {
        return ResponseEntity.ok(advisorService.getPendingActionCount(id));
    }
}
