package com.wealth.management.portfolio.controller;

import com.wealth.management.common.dto.ApiResponse;
import com.wealth.management.portfolio.dto.FeeDTO;
import com.wealth.management.portfolio.service.FeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/fees")
public class FeesController {
    private final FeeService feeService;

    public FeesController(FeeService feeService) {
        this.feeService = feeService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FeeDTO>> createFee(@Valid @RequestBody FeeDTO dto) {
        FeeDTO created = feeService.createFee(dto);
        return ResponseEntity.ok(ApiResponse.success(created, "Fee created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FeeDTO>> getFeeById(@PathVariable Long id) {
        FeeDTO fee = feeService.getFeeById(id);
        return ResponseEntity.ok(ApiResponse.success(fee, "Fee retrieved"));
    }

    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<ApiResponse<List<FeeDTO>>> getFeesByPortfolio(@PathVariable Long portfolioId) {
        List<FeeDTO> fees = feeService.getFeesByPortfolio(portfolioId);
        return ResponseEntity.ok(ApiResponse.success(fees, "Fees retrieved"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FeeDTO>> updateFee(@PathVariable Long id, @Valid @RequestBody FeeDTO dto) {
        FeeDTO updated = feeService.updateFee(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Fee updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFee(@PathVariable Long id) {
        feeService.deleteFee(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Fee deleted"));
    }

    @GetMapping("/portfolio/{portfolioId}/total-annual")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getTotalAnnualFees(@PathVariable Long portfolioId) {
        BigDecimal totalFees = feeService.calculateTotalAnnualFees(portfolioId);
        Map<String, BigDecimal> response = new HashMap<>();
        response.put("totalAnnualFees", totalFees);
        return ResponseEntity.ok(ApiResponse.success(response, "Total annual fees calculated"));
    }
}
