package com.wealth.management.client.service;

import com.wealth.management.client.dto.ClientDTO;
import com.wealth.management.client.entity.Client;
import com.wealth.management.client.repository.ClientRepository;
import com.wealth.management.common.exception.ResourceNotFoundException;
import com.wealth.management.common.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Client Service - Handles all business logic for client management.
 * Includes CRUD operations, client lifecycle, and household relationships.
 */
@Slf4j
@Service
@Transactional
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    /**
     * Create a new client.
     */
    public ClientDTO createClient(ClientDTO clientDTO) {
        log.info("Creating client with email: {}", clientDTO.getEmail());
        
        // Validate email uniqueness
        if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            throw new ValidationException("Client with email " + clientDTO.getEmail() + " already exists");
        }

        Client client = Client.builder()
                .name(clientDTO.getName())
                .email(clientDTO.getEmail())
                .phone(clientDTO.getPhone())
                .riskProfile(Client.RiskProfile.valueOf(clientDTO.getRiskProfile()))
                .netWorth(clientDTO.getNetWorth())
                .advisorId(clientDTO.getAdvisorId())
                .householdId(clientDTO.getHouseholdId())
                .status(Client.ClientStatus.ONBOARDING)
                .build();

        client = clientRepository.save(client);
        log.info("Client created successfully with ID: {}", client.getId());
        return ClientDTO.fromEntity(client);
    }

    /**
     * Get client by ID.
     */
    public ClientDTO getClientById(Long id) {
        log.debug("Fetching client with ID: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + id));
        return ClientDTO.fromEntity(client);
    }

    /**
     * Get all clients with pagination.
     */
    public List<ClientDTO> getAllClients() {
        log.debug("Fetching all clients");
        return clientRepository.findAll().stream()
                .map(ClientDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get clients by advisor ID.
     */
    public List<ClientDTO> getClientsByAdvisor(Long advisorId) {
        log.debug("Fetching clients for advisor: {}", advisorId);
        return clientRepository.findByAdvisorId(advisorId).stream()
                .map(ClientDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get clients by household ID.
     */
    public List<ClientDTO> getClientsByHousehold(Long householdId) {
        log.debug("Fetching clients for household: {}", householdId);
        return clientRepository.findByHouseholdId(householdId).stream()
                .map(ClientDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update an existing client.
     */
    public ClientDTO updateClient(Long id, ClientDTO clientDTO) {
        log.info("Updating client with ID: {}", id);
        
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + id));

        // Update only if changed and validate email uniqueness
        if (!client.getEmail().equals(clientDTO.getEmail())) {
            if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
                throw new ValidationException("Client with email " + clientDTO.getEmail() + " already exists");
            }
            client.setEmail(clientDTO.getEmail());
        }

        client.setName(clientDTO.getName());
        client.setPhone(clientDTO.getPhone());
        client.setRiskProfile(Client.RiskProfile.valueOf(clientDTO.getRiskProfile()));
        client.setNetWorth(clientDTO.getNetWorth());
        client.setAdvisorId(clientDTO.getAdvisorId());
        client.setHouseholdId(clientDTO.getHouseholdId());

        client = clientRepository.save(client);
        log.info("Client updated successfully with ID: {}", id);
        return ClientDTO.fromEntity(client);
    }

    /**
     * Delete a client.
     */
    public void deleteClient(Long id) {
        log.info("Deleting client with ID: {}", id);
        
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + id));
        
        clientRepository.delete(client);
        log.info("Client deleted successfully with ID: {}", id);
    }

    /**
     * Mark client as active.
     */
    public ClientDTO activateClient(Long id) {
        log.info("Activating client with ID: {}", id);
        
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + id));
        
        client.setStatus(Client.ClientStatus.ACTIVE);
        client = clientRepository.save(client);
        return ClientDTO.fromEntity(client);
    }

    /**
     * Get active clients count for an advisor.
     */
    public long getActiveClientCountForAdvisor(Long advisorId) {
        return clientRepository.countByAdvisorId(advisorId);
    }
}
