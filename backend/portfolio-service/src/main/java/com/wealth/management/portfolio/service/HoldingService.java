package com.wealth.management.portfolio.service;

import com.wealth.management.common.exception.ResourceNotFoundException;
import com.wealth.management.portfolio.dto.HoldingDTO;
import com.wealth.management.portfolio.entity.Holding;
import com.wealth.management.portfolio.provider.MarketDataProvider;
import com.wealth.management.portfolio.repository.HoldingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class HoldingService {
    private final HoldingRepository holdingRepository;
    private final MarketDataProvider marketDataProvider;

    public HoldingService(HoldingRepository holdingRepository, MarketDataProvider marketDataProvider) {
        this.holdingRepository = holdingRepository;
        this.marketDataProvider = marketDataProvider;
    }

    public HoldingDTO createHolding(HoldingDTO dto) {
        // Optionally fetch real price if market data provider available
        BigDecimal currentPrice = marketDataProvider.getCurrentPrice(dto.getSymbol());
        if (currentPrice != null) {
            dto.setCurrentPrice(currentPrice);
        }

        Holding holding = dto.toEntity();
        Holding saved = holdingRepository.save(holding);
        return HoldingDTO.fromEntity(saved);
    }

    public HoldingDTO getHoldingById(Long id) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found with id: " + id));
        return HoldingDTO.fromEntity(holding);
    }

    public List<HoldingDTO> getHoldingsByPortfolio(Long portfolioId) {
        return holdingRepository.findByPortfolioIdOrderByValueDesc(portfolioId)
                .stream()
                .map(HoldingDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<Holding> getHoldingsByPortfolioEntity(Long portfolioId) {
        return holdingRepository.findByPortfolioId(portfolioId);
    }

    public HoldingDTO updateHolding(Long id, HoldingDTO dto) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found with id: " + id));

        holding.setQuantity(dto.getQuantity());
        holding.setPurchasePrice(dto.getPurchasePrice());

        // Update current price from market data provider
        BigDecimal currentPrice = marketDataProvider.getCurrentPrice(dto.getSymbol());
        if (currentPrice != null) {
            holding.setCurrentPrice(currentPrice);
        } else {
            holding.setCurrentPrice(dto.getCurrentPrice());
        }

        Holding updated = holdingRepository.save(holding);
        return HoldingDTO.fromEntity(updated);
    }

    public void deleteHolding(Long id) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found with id: " + id));
        holdingRepository.delete(holding);
    }

    public void updateCurrentPrices(Long portfolioId) {
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);

        for (Holding holding : holdings) {
            BigDecimal currentPrice = marketDataProvider.getCurrentPrice(holding.getSymbol());
            if (currentPrice != null && currentPrice.signum() > 0) {
                holding.setCurrentPrice(currentPrice);
            }
        }

        holdingRepository.saveAll(holdings);
    }

    public long countByPortfolio(Long portfolioId) {
        return holdingRepository.countByPortfolioId(portfolioId);
    }
}
