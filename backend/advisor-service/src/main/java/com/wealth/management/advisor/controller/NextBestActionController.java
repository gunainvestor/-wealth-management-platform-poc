package com.wealth.management.advisor.controller;

import com.wealth.management.advisor.dto.NextBestActionDTO;
import com.wealth.management.advisor.service.NextBestActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Next Best Action management
 */
@RestController
@RequestMapping("/api/next-best-actions")
@RequiredArgsConstructor
public class NextBestActionController {
    private final NextBestActionService nextBestActionService;

    @PostMapping
    public ResponseEntity<NextBestActionDTO> createAction(@Valid @RequestBody NextBestActionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nextBestActionService.createAction(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NextBestActionDTO> getAction(@PathVariable Long id) {
        return ResponseEntity.ok(nextBestActionService.getActionById(id));
    }

    @GetMapping("/advisor/{advisorId}")
    public ResponseEntity<List<NextBestActionDTO>> getAdvisorActions(@PathVariable Long advisorId) {
        return ResponseEntity.ok(nextBestActionService.getAdvisorActions(advisorId));
    }

    @GetMapping("/advisor/{advisorId}/pending")
    public ResponseEntity<List<NextBestActionDTO>> getPendingActions(@PathVariable Long advisorId) {
        return ResponseEntity.ok(nextBestActionService.getPendingActions(advisorId));
    }

    @GetMapping("/advisor/{advisorId}/critical")
    public ResponseEntity<List<NextBestActionDTO>> getCriticalActions(@PathVariable Long advisorId) {
        return ResponseEntity.ok(nextBestActionService.getCriticalActions(advisorId));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<NextBestActionDTO>> getClientActions(@PathVariable Long clientId) {
        return ResponseEntity.ok(nextBestActionService.getClientActions(clientId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NextBestActionDTO> updateAction(
            @PathVariable Long id,
            @Valid @RequestBody NextBestActionDTO dto) {
        return ResponseEntity.ok(nextBestActionService.updateAction(id, dto));
    }

    @PostMapping("/{id}/mark-in-progress")
    public ResponseEntity<NextBestActionDTO> markInProgress(@PathVariable Long id) {
        return ResponseEntity.ok(nextBestActionService.markInProgress(id));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<NextBestActionDTO> completeAction(@PathVariable Long id) {
        return ResponseEntity.ok(nextBestActionService.completeAction(id));
    }

    @PostMapping("/{advisorId}/create-at-risk/{clientId}/{portfolioId}")
    public ResponseEntity<NextBestActionDTO> createAtRiskAlert(
            @PathVariable Long advisorId,
            @PathVariable Long clientId,
            @PathVariable Long portfolioId,
            @RequestParam String reason) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nextBestActionService.createAtRiskAlert(advisorId, clientId, portfolioId, reason));
    }

    @PostMapping("/{advisorId}/create-goal-off-track/{clientId}/{portfolioId}")
    public ResponseEntity<NextBestActionDTO> createGoalOffTrackAction(
            @PathVariable Long advisorId,
            @PathVariable Long clientId,
            @PathVariable Long portfolioId,
            @RequestParam String goalName) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nextBestActionService.createGoalOffTrackAction(advisorId, clientId, portfolioId, goalName));
    }

    @PostMapping("/{advisorId}/create-drift/{clientId}/{portfolioId}")
    public ResponseEntity<NextBestActionDTO> createDriftAction(
            @PathVariable Long advisorId,
            @PathVariable Long clientId,
            @PathVariable Long portfolioId,
            @RequestParam String assetClass,
            @RequestParam double driftPct) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nextBestActionService.createDriftAction(advisorId, clientId, portfolioId, assetClass, driftPct));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAction(@PathVariable Long id) {
        nextBestActionService.deleteAction(id);
        return ResponseEntity.noContent().build();
    }
}
