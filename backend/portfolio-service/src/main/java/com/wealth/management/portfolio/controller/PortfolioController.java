package com.wealth.management.portfolio.controller;

import com.wealth.management.common.dto.ApiResponse;
import com.wealth.management.portfolio.dto.AllocationDTO;
import com.wealth.management.portfolio.dto.PortfolioDTO;
import com.wealth.management.portfolio.dto.PortfolioPerformanceDTO;
import com.wealth.management.portfolio.dto.RebalanceAlertDTO;
import com.wealth.management.portfolio.service.PortfolioService;
import com.wealth.management.portfolio.service.RebalanceAlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {
    private final PortfolioService portfolioService;
    private final RebalanceAlertService rebalanceAlertService;

    public PortfolioController(PortfolioService portfolioService, RebalanceAlertService rebalanceAlertService) {
        this.portfolioService = portfolioService;
        this.rebalanceAlertService = rebalanceAlertService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PortfolioDTO>> createPortfolio(@Valid @RequestBody PortfolioDTO dto) {
        PortfolioDTO created = portfolioService.createPortfolio(dto);
        return ResponseEntity.ok(ApiResponse.success(created, "Portfolio created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PortfolioDTO>>> getAllPortfolios() {
        List<PortfolioDTO> portfolios = portfolioService.getAllPortfolios();
        return ResponseEntity.ok(ApiResponse.success(portfolios, "Portfolios retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PortfolioDTO>> getPortfolioById(@PathVariable Long id) {
        PortfolioDTO portfolio = portfolioService.getPortfolioById(id);
        return ResponseEntity.ok(ApiResponse.success(portfolio, "Portfolio retrieved"));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<ApiResponse<List<PortfolioDTO>>> getPortfoliosByClient(@PathVariable Long clientId) {
        List<PortfolioDTO> portfolios = portfolioService.getPortfoliosByClient(clientId);
        return ResponseEntity.ok(ApiResponse.success(portfolios, "Client portfolios retrieved"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PortfolioDTO>> updatePortfolio(@PathVariable Long id, @Valid @RequestBody PortfolioDTO dto) {
        PortfolioDTO updated = portfolioService.updatePortfolio(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Portfolio updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePortfolio(@PathVariable Long id) {
        portfolioService.deletePortfolio(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Portfolio deleted"));
    }

    @GetMapping("/{id}/performance")
    public ResponseEntity<ApiResponse<PortfolioPerformanceDTO>> getPerformance(@PathVariable Long id) {
        PortfolioPerformanceDTO performance = portfolioService.getPerformance(id);
        return ResponseEntity.ok(ApiResponse.success(performance, "Performance calculated"));
    }

    @GetMapping("/{id}/allocation")
    public ResponseEntity<ApiResponse<AllocationDTO>> getAllocation(@PathVariable Long id) {
        AllocationDTO allocation = rebalanceAlertService.getAllocation(id);
        return ResponseEntity.ok(ApiResponse.success(allocation, "Allocation calculated"));
    }

    @PostMapping("/{id}/check-drift")
    public ResponseEntity<ApiResponse<Void>> checkDriftAndCreateAlerts(@PathVariable Long id) {
        rebalanceAlertService.checkAndCreateAlerts(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Drift analysis completed"));
    }

    @GetMapping("/{id}/rebalance-alerts")
    public ResponseEntity<ApiResponse<List<RebalanceAlertDTO>>> getRebalanceAlerts(@PathVariable Long id) {
        var alerts = rebalanceAlertService.getActiveAlerts(id);
        return ResponseEntity.ok(ApiResponse.success(alerts, "Rebalance alerts retrieved"));
    }
}
