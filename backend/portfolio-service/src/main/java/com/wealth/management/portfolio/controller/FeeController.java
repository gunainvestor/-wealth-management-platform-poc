package com.wealth.management.portfolio.controller;

import com.wealth.management.common.dto.ApiResponse;
import com.wealth.management.portfolio.dto.HoldingDTO;
import com.wealth.management.portfolio.service.HoldingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/holdings")
public class HoldingController {
    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HoldingDTO>> createHolding(@Valid @RequestBody HoldingDTO dto) {
        HoldingDTO created = holdingService.createHolding(dto);
        return ResponseEntity.ok(ApiResponse.success(created, "Holding created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HoldingDTO>> getHoldingById(@PathVariable Long id) {
        HoldingDTO holding = holdingService.getHoldingById(id);
        return ResponseEntity.ok(ApiResponse.success(holding, "Holding retrieved"));
    }

    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<ApiResponse<List<HoldingDTO>>> getHoldingsByPortfolio(@PathVariable Long portfolioId) {
        List<HoldingDTO> holdings = holdingService.getHoldingsByPortfolio(portfolioId);
        return ResponseEntity.ok(ApiResponse.success(holdings, "Holdings retrieved"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HoldingDTO>> updateHolding(@PathVariable Long id, @Valid @RequestBody HoldingDTO dto) {
        HoldingDTO updated = holdingService.updateHolding(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Holding updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHolding(@PathVariable Long id) {
        holdingService.deleteHolding(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Holding deleted"));
    }

    @PostMapping("/portfolio/{portfolioId}/refresh-prices")
    public ResponseEntity<ApiResponse<Void>> refreshPrices(@PathVariable Long portfolioId) {
        holdingService.updateCurrentPrices(portfolioId);
        return ResponseEntity.ok(ApiResponse.success(null, "Prices updated"));
    }
}
