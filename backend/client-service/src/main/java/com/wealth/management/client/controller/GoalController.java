package com.wealth.management.client.controller;

import com.wealth.management.client.dto.GoalDTO;
import com.wealth.management.client.service.GoalService;
import com.wealth.management.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Goal REST Controller - Exposes CRUD endpoints for goal management.
 */
@Slf4j
@RestController
@RequestMapping("/api/goals")
public class GoalController {

    @Autowired
    private GoalService goalService;

    /**
     * Create a new goal.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<GoalDTO>> createGoal(@Valid @RequestBody GoalDTO goalDTO) {
        log.info("POST /api/goals - Creating new goal");
        GoalDTO created = goalService.createGoal(goalDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Goal created successfully"));
    }

    /**
     * Get goal by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalDTO>> getGoalById(@PathVariable Long id) {
        log.info("GET /api/goals/{} - Fetching goal", id);
        GoalDTO goal = goalService.getGoalById(id);
        return ResponseEntity.ok(ApiResponse.success(goal));
    }

    /**
     * Get all goals for a client.
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<ApiResponse<List<GoalDTO>>> getGoalsByClient(@PathVariable Long clientId) {
        log.info("GET /api/goals/client/{} - Fetching goals for client", clientId);
        List<GoalDTO> goals = goalService.getGoalsByClient(clientId);
        return ResponseEntity.ok(ApiResponse.success(goals));
    }

    /**
     * Update a goal.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalDTO>> updateGoal(@PathVariable Long id, @Valid @RequestBody GoalDTO goalDTO) {
        log.info("PUT /api/goals/{} - Updating goal", id);
        GoalDTO updated = goalService.updateGoal(id, goalDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Goal updated successfully"));
    }

    /**
     * Delete a goal.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long id) {
        log.info("DELETE /api/goals/{} - Deleting goal", id);
        goalService.deleteGoal(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Goal deleted successfully"));
    }

    /**
     * Get off-track goals (advisor alert feature).
     */
    @GetMapping("/alerts/off-track")
    public ResponseEntity<ApiResponse<List<GoalDTO>>> getOffTrackGoals() {
        log.info("GET /api/goals/alerts/off-track - Fetching off-track goals");
        List<GoalDTO> goals = goalService.getOffTrackGoals();
        return ResponseEntity.ok(ApiResponse.success(goals));
    }

    /**
     * Get at-risk goals (advisor alert feature).
     */
    @GetMapping("/alerts/at-risk")
    public ResponseEntity<ApiResponse<List<GoalDTO>>> getAtRiskGoals() {
        log.info("GET /api/goals/alerts/at-risk - Fetching at-risk goals");
        List<GoalDTO> goals = goalService.getAtRiskGoals();
        return ResponseEntity.ok(ApiResponse.success(goals));
    }
}
