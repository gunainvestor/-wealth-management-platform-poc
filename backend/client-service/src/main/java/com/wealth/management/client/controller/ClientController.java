package com.wealth.management.client.controller;

import com.wealth.management.client.dto.ClientDTO;
import com.wealth.management.client.service.ClientService;
import com.wealth.management.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Client REST Controller - Exposes CRUD endpoints for client management.
 */
@Slf4j
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    /**
     * Create a new client.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ClientDTO>> createClient(@Valid @RequestBody ClientDTO clientDTO) {
        log.info("POST /api/clients - Creating new client");
        ClientDTO created = clientService.createClient(clientDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Client created successfully"));
    }

    /**
     * Get client by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientDTO>> getClientById(@PathVariable Long id) {
        log.info("GET /api/clients/{} - Fetching client", id);
        ClientDTO client = clientService.getClientById(id);
        return ResponseEntity.ok(ApiResponse.success(client));
    }

    /**
     * Get all clients.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientDTO>>> getAllClients() {
        log.info("GET /api/clients - Fetching all clients");
        List<ClientDTO> clients = clientService.getAllClients();
        return ResponseEntity.ok(ApiResponse.success(clients));
    }

    /**
     * Get clients by advisor.
     */
    @GetMapping("/advisor/{advisorId}")
    public ResponseEntity<ApiResponse<List<ClientDTO>>> getClientsByAdvisor(@PathVariable Long advisorId) {
        log.info("GET /api/clients/advisor/{} - Fetching clients for advisor", advisorId);
        List<ClientDTO> clients = clientService.getClientsByAdvisor(advisorId);
        return ResponseEntity.ok(ApiResponse.success(clients));
    }

    /**
     * Get clients by household.
     */
    @GetMapping("/household/{householdId}")
    public ResponseEntity<ApiResponse<List<ClientDTO>>> getClientsByHousehold(@PathVariable Long householdId) {
        log.info("GET /api/clients/household/{} - Fetching clients for household", householdId);
        List<ClientDTO> clients = clientService.getClientsByHousehold(householdId);
        return ResponseEntity.ok(ApiResponse.success(clients));
    }

    /**
     * Update a client.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientDTO>> updateClient(@PathVariable Long id, @Valid @RequestBody ClientDTO clientDTO) {
        log.info("PUT /api/clients/{} - Updating client", id);
        ClientDTO updated = clientService.updateClient(id, clientDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Client updated successfully"));
    }

    /**
     * Delete a client.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClient(@PathVariable Long id) {
        log.info("DELETE /api/clients/{} - Deleting client", id);
        clientService.deleteClient(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Client deleted successfully"));
    }

    /**
     * Activate a client (mark as active).
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<ClientDTO>> activateClient(@PathVariable Long id) {
        log.info("POST /api/clients/{}/activate - Activating client", id);
        ClientDTO activated = clientService.activateClient(id);
        return ResponseEntity.ok(ApiResponse.success(activated, "Client activated successfully"));
    }
}
