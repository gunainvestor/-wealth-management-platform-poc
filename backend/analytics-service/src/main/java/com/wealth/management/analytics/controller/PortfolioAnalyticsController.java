package com.wealth.management.analytics.controller;

import com.wealth.management.analytics.dto.PortfolioSnapshotDTO;
import com.wealth.management.analytics.service.PortfolioAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for Portfolio Analytics
 */
@RestController
@RequestMapping("/api/analytics/portfolio")
@RequiredArgsConstructor
public class PortfolioAnalyticsController {
    private final PortfolioAnalyticsService portfolioAnalyticsService;

    @PostMapping
    public ResponseEntity<PortfolioSnapshotDTO> createSnapshot(@Valid @RequestBody PortfolioSnapshotDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(portfolioAnalyticsService.createSnapshot(dto));
    }

    @GetMapping("/{portfolioId}/latest")
    public ResponseEntity<PortfolioSnapshotDTO> getLatestSnapshot(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(portfolioAnalyticsService.getLatestSnapshot(portfolioId));
    }

    @GetMapping("/{portfolioId}/baseline")
    public ResponseEntity<PortfolioSnapshotDTO> getBaselineSnapshot(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(portfolioAnalyticsService.getBaselineSnapshot(portfolioId));
    }

    @GetMapping("/{portfolioId}/snapshots")
    public ResponseEntity<List<PortfolioSnapshotDTO>> getPortfolioSnapshots(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(portfolioAnalyticsService.getPortfolioSnapshots(portfolioId));
    }

    @GetMapping("/{portfolioId}/snapshots/range")
    public ResponseEntity<List<PortfolioSnapshotDTO>> getSnapshotsByDateRange(
            @PathVariable Long portfolioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(portfolioAnalyticsService.getSnapshotsByDateRange(portfolioId, startDate, endDate));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<PortfolioSnapshotDTO>> getClientSnapshots(@PathVariable Long clientId) {
        return ResponseEntity.ok(portfolioAnalyticsService.getClientSnapshots(clientId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSnapshot(@PathVariable Long id) {
        portfolioAnalyticsService.deleteSnapshot(id);
        return ResponseEntity.noContent().build();
    }
}
