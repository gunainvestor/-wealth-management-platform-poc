package com.wealth.management.advisor.controller;

import com.wealth.management.advisor.dto.BookOfBusinessDTO;
import com.wealth.management.advisor.service.BookOfBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Book of Business management
 */
@RestController
@RequestMapping("/api/book-of-business")
@RequiredArgsConstructor
public class BookOfBusinessController {
    private final BookOfBusinessService bookOfBusinessService;

    @PostMapping
    public ResponseEntity<BookOfBusinessDTO> createBookOfBusiness(@Valid @RequestBody BookOfBusinessDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookOfBusinessService.createBookOfBusiness(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookOfBusinessDTO> getBookOfBusiness(@PathVariable Long id) {
        return ResponseEntity.ok(bookOfBusinessService.getBookOfBusinessById(id));
    }

    @GetMapping("/advisor/{advisorId}")
    public ResponseEntity<List<BookOfBusinessDTO>> getAdvisorBookOfBusiness(@PathVariable Long advisorId) {
        return ResponseEntity.ok(bookOfBusinessService.getAdvisorBookOfBusiness(advisorId));
    }

    @GetMapping("/advisor/{advisorId}/at-risk")
    public ResponseEntity<List<BookOfBusinessDTO>> getAtRiskClients(@PathVariable Long advisorId) {
        return ResponseEntity.ok(bookOfBusinessService.getAtRiskClients(advisorId));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<BookOfBusinessDTO>> getClientBookOfBusiness(@PathVariable Long clientId) {
        return ResponseEntity.ok(bookOfBusinessService.getClientBookOfBusiness(clientId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookOfBusinessDTO> updateBookOfBusiness(
            @PathVariable Long id,
            @Valid @RequestBody BookOfBusinessDTO dto) {
        return ResponseEntity.ok(bookOfBusinessService.updateBookOfBusiness(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookOfBusiness(@PathVariable Long id) {
        bookOfBusinessService.deleteBookOfBusiness(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/mark-at-risk")
    public ResponseEntity<BookOfBusinessDTO> markAsAtRisk(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(bookOfBusinessService.markAsAtRisk(id, reason));
    }

    @PostMapping("/{id}/resolve-at-risk")
    public ResponseEntity<BookOfBusinessDTO> resolveAtRisk(@PathVariable Long id) {
        return ResponseEntity.ok(bookOfBusinessService.resolveAtRisk(id));
    }
}
