package com.wealth.management.client.controller;

import com.wealth.management.client.dto.HouseholdDTO;
import com.wealth.management.client.service.HouseholdService;
import com.wealth.management.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Household REST Controller - Exposes CRUD endpoints for household management.
 */
@Slf4j
@RestController
@RequestMapping("/api/households")
public class HouseholdController {

    @Autowired
    private HouseholdService householdService;

    /**
     * Create a new household.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<HouseholdDTO>> createHousehold(@Valid @RequestBody HouseholdDTO householdDTO) {
        log.info("POST /api/households - Creating new household");
        HouseholdDTO created = householdService.createHousehold(householdDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Household created successfully"));
    }

    /**
     * Get household by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HouseholdDTO>> getHouseholdById(@PathVariable Long id) {
        log.info("GET /api/households/{} - Fetching household", id);
        HouseholdDTO household = householdService.getHouseholdById(id);
        return ResponseEntity.ok(ApiResponse.success(household));
    }

    /**
     * Get all households.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<HouseholdDTO>>> getAllHouseholds() {
        log.info("GET /api/households - Fetching all households");
        List<HouseholdDTO> households = householdService.getAllHouseholds();
        return ResponseEntity.ok(ApiResponse.success(households));
    }

    /**
     * Get households by advisor.
     */
    @GetMapping("/advisor/{advisorId}")
    public ResponseEntity<ApiResponse<List<HouseholdDTO>>> getHouseholdsByAdvisor(@PathVariable Long advisorId) {
        log.info("GET /api/households/advisor/{} - Fetching households for advisor", advisorId);
        List<HouseholdDTO> households = householdService.getHouseholdsByAdvisor(advisorId);
        return ResponseEntity.ok(ApiResponse.success(households));
    }

    /**
     * Update a household.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HouseholdDTO>> updateHousehold(@PathVariable Long id, @Valid @RequestBody HouseholdDTO householdDTO) {
        log.info("PUT /api/households/{} - Updating household", id);
        HouseholdDTO updated = householdService.updateHousehold(id, householdDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Household updated successfully"));
    }

    /**
     * Delete a household.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHousehold(@PathVariable Long id) {
        log.info("DELETE /api/households/{} - Deleting household", id);
        householdService.deleteHousehold(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Household deleted successfully"));
    }
}
