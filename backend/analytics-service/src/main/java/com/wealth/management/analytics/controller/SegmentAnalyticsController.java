package com.wealth.management.analytics.controller;

import com.wealth.management.analytics.dto.ClientSegmentDTO;
import com.wealth.management.analytics.service.SegmentAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Segment Analytics
 */
@RestController
@RequestMapping("/api/analytics/segments")
@RequiredArgsConstructor
public class SegmentAnalyticsController {
    private final SegmentAnalyticsService segmentAnalyticsService;

    @PostMapping
    public ResponseEntity<ClientSegmentDTO> createSegment(@Valid @RequestBody ClientSegmentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(segmentAnalyticsService.createSegment(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientSegmentDTO> getSegment(@PathVariable Long id) {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentById(id));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ClientSegmentDTO> getSegmentByName(@PathVariable String name) {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentByName(name));
    }

    @GetMapping
    public ResponseEntity<List<ClientSegmentDTO>> getAllSegments() {
        return ResponseEntity.ok(segmentAnalyticsService.getAllSegments());
    }

    @GetMapping("/by-risk/{riskProfile}")
    public ResponseEntity<List<ClientSegmentDTO>> getSegmentsByRiskProfile(@PathVariable String riskProfile) {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentsByRiskProfile(riskProfile));
    }

    @GetMapping("/by-strategy/{strategy}")
    public ResponseEntity<List<ClientSegmentDTO>> getSegmentsByStrategy(@PathVariable String strategy) {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentsByStrategy(strategy));
    }

    @GetMapping("/sorted-by-aum")
    public ResponseEntity<List<ClientSegmentDTO>> getSegmentsByAUM() {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentsByAUM());
    }

    @GetMapping("/sorted-by-count")
    public ResponseEntity<List<ClientSegmentDTO>> getSegmentsByClientCount() {
        return ResponseEntity.ok(segmentAnalyticsService.getSegmentsByClientCount());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientSegmentDTO> updateSegment(
            @PathVariable Long id,
            @Valid @RequestBody ClientSegmentDTO dto) {
        return ResponseEntity.ok(segmentAnalyticsService.updateSegment(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSegment(@PathVariable Long id) {
        segmentAnalyticsService.deleteSegment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hnw")
    public ResponseEntity<?> getHighNetWorthSegment() {
        ClientSegmentDTO segment = segmentAnalyticsService.getHighNetWorthSegment();
        return segment != null ? ResponseEntity.ok(segment) : ResponseEntity.notFound().build();
    }

    @GetMapping("/mass-affluent")
    public ResponseEntity<?> getMassAfluentSegment() {
        ClientSegmentDTO segment = segmentAnalyticsService.getMassAfluentSegment();
        return segment != null ? ResponseEntity.ok(segment) : ResponseEntity.notFound().build();
    }
}
