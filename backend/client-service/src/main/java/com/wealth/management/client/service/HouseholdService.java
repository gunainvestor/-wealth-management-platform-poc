package com.wealth.management.client.service;

import com.wealth.management.client.dto.HouseholdDTO;
import com.wealth.management.client.entity.Household;
import com.wealth.management.client.repository.HouseholdRepository;
import com.wealth.management.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Household Service - Handles all business logic for household management.
 * Allows aggregation of multiple clients' wealth and portfolios.
 */
@Slf4j
@Service
@Transactional
public class HouseholdService {

    @Autowired
    private HouseholdRepository householdRepository;

    /**
     * Create a new household.
     */
    public HouseholdDTO createHousehold(HouseholdDTO householdDTO) {
        log.info("Creating household: {}", householdDTO.getName());
        
        Household household = Household.builder()
                .name(householdDTO.getName())
                .description(householdDTO.getDescription())
                .primaryAdvisorId(householdDTO.getPrimaryAdvisorId())
                .build();

        household = householdRepository.save(household);
        log.info("Household created successfully with ID: {}", household.getId());
        return HouseholdDTO.fromEntity(household);
    }

    /**
     * Get household by ID.
     */
    public HouseholdDTO getHouseholdById(Long id) {
        log.debug("Fetching household with ID: {}", id);
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found with ID: " + id));
        return HouseholdDTO.fromEntity(household);
    }

    /**
     * Get all households.
     */
    public List<HouseholdDTO> getAllHouseholds() {
        log.debug("Fetching all households");
        return householdRepository.findAll().stream()
                .map(HouseholdDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get households by advisor.
     */
    public List<HouseholdDTO> getHouseholdsByAdvisor(Long advisorId) {
        log.debug("Fetching households for advisor: {}", advisorId);
        return householdRepository.findByPrimaryAdvisorId(advisorId).stream()
                .map(HouseholdDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update a household.
     */
    public HouseholdDTO updateHousehold(Long id, HouseholdDTO householdDTO) {
        log.info("Updating household with ID: {}", id);
        
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found with ID: " + id));

        household.setName(householdDTO.getName());
        household.setDescription(householdDTO.getDescription());
        household.setPrimaryAdvisorId(householdDTO.getPrimaryAdvisorId());

        household = householdRepository.save(household);
        log.info("Household updated successfully with ID: {}", id);
        return HouseholdDTO.fromEntity(household);
    }

    /**
     * Delete a household.
     */
    public void deleteHousehold(Long id) {
        log.info("Deleting household with ID: {}", id);
        
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found with ID: " + id));
        
        householdRepository.delete(household);
        log.info("Household deleted successfully with ID: {}", id);
    }
}
