package com.wealth.management.portfolio.service;

import com.wealth.management.common.exception.ResourceNotFoundException;
import com.wealth.management.portfolio.dto.FeeDTO;
import com.wealth.management.portfolio.entity.Fee;
import com.wealth.management.portfolio.repository.FeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FeeService {
    private final FeeRepository feeRepository;

    public FeeService(FeeRepository feeRepository) {
        this.feeRepository = feeRepository;
    }

    public FeeDTO createFee(FeeDTO dto) {
        Fee fee = dto.toEntity();
        Fee saved = feeRepository.save(fee);
        return FeeDTO.fromEntity(saved);
    }

    public FeeDTO getFeeById(Long id) {
        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee not found with id: " + id));
        return FeeDTO.fromEntity(fee);
    }

    public List<FeeDTO> getFeesByPortfolio(Long portfolioId) {
        return feeRepository.findByPortfolioId(portfolioId)
                .stream()
                .map(FeeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public FeeDTO updateFee(Long id, FeeDTO dto) {
        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee not found with id: " + id));

        fee.setFeeType(dto.getFeeType());
        fee.setRatePct(dto.getRatePct());
        fee.setAnnualAmount(dto.getAnnualAmount());
        fee.setDescription(dto.getDescription());

        Fee updated = feeRepository.save(fee);
        return FeeDTO.fromEntity(updated);
    }

    public void deleteFee(Long id) {
        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee not found with id: " + id));
        feeRepository.delete(fee);
    }

    public BigDecimal calculateTotalAnnualFees(Long portfolioId) {
        return feeRepository.findByPortfolioId(portfolioId)
                .stream()
                .map(Fee::getAnnualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
