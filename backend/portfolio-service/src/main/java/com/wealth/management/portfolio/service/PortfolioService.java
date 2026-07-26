package com.wealth.management.portfolio.service;

import com.wealth.management.common.exception.ResourceNotFoundException;
import com.wealth.management.common.exception.ValidationException;
import com.wealth.management.portfolio.dto.PortfolioDTO;
import com.wealth.management.portfolio.dto.PortfolioPerformanceDTO;
import com.wealth.management.portfolio.entity.Portfolio;
import com.wealth.management.portfolio.repository.PortfolioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    private final HoldingService holdingService;

    public PortfolioService(PortfolioRepository portfolioRepository, HoldingService holdingService) {
        this.portfolioRepository = portfolioRepository;
        this.holdingService = holdingService;
    }

    public PortfolioDTO createPortfolio(PortfolioDTO dto) {
        // Validate client doesn't already have a portfolio with same name
        portfolioRepository.findByClientIdAndName(dto.getClientId(), dto.getName())
                .ifPresent(p -> {
                    throw new ValidationException("Portfolio with name '" + dto.getName() + "' already exists for this client");
                });

        Portfolio portfolio = dto.toEntity();
        Portfolio saved = portfolioRepository.save(portfolio);
        return PortfolioDTO.fromEntity(saved);
    }

    public PortfolioDTO getPortfolioById(Long id) {
        Portfolio portfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));
        return PortfolioDTO.fromEntity(portfolio);
    }

    public List<PortfolioDTO> getPortfoliosByClient(Long clientId) {
        return portfolioRepository.findByClientIdOrderByUpdatedDesc(clientId)
                .stream()
                .map(PortfolioDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<PortfolioDTO> getAllPortfolios() {
        return portfolioRepository.findAll()
                .stream()
                .map(PortfolioDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public PortfolioDTO updatePortfolio(Long id, PortfolioDTO dto) {
        Portfolio portfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));

        portfolio.setName(dto.getName());
        portfolio.setTargetAllocation(dto.getTargetAllocation());

        Portfolio updated = portfolioRepository.save(portfolio);
        return PortfolioDTO.fromEntity(updated);
    }

    public void deletePortfolio(Long id) {
        Portfolio portfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + id));
        portfolioRepository.delete(portfolio);
    }

    public PortfolioPerformanceDTO getPerformance(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found with id: " + portfolioId));

        // Calculate based on holdings
        var holdings = holdingService.getHoldingsByPortfolio(portfolioId);

        BigDecimal totalValue = holdings.stream()
                .map(h -> h.getCurrentPrice().multiply(h.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCostBasis = holdings.stream()
                .map(h -> h.getPurchasePrice().multiply(h.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalUnrealizedGain = totalValue.subtract(totalCostBasis);

        BigDecimal gainLossPercentage = totalCostBasis.signum() > 0
                ? totalUnrealizedGain.divide(totalCostBasis, 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        PortfolioPerformanceDTO performance = new PortfolioPerformanceDTO();
        performance.setPortfolioId(portfolioId);
        performance.setTotalValue(totalValue);
        performance.setPreviousValue(portfolio.getLastRebalanceValue());
        performance.setGainLoss(totalUnrealizedGain);
        performance.setGainLossPercentage(gainLossPercentage);
        performance.setTotalCostBasis(totalCostBasis);
        performance.setTotalUnrealizedGain(totalUnrealizedGain);

        return performance;
    }

    public long countByClient(Long clientId) {
        return portfolioRepository.countByClientId(clientId);
    }
}
