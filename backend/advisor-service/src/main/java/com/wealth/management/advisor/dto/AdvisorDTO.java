package com.wealth.management.advisor.dto;

import com.wealth.management.advisor.entity.Advisor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdvisorDTO {
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "License number is required")
    private String licenseNumber;

    @DecimalMin(value = "0.0", message = "AUM must be >= 0")
    private BigDecimal assetsUnderManagement;

    @Min(value = 0, message = "Client count must be >= 0")
    private Integer clientCount;

    private String specialization;

    @NotBlank(message = "Status is required")
    private String status;

    public static AdvisorDTO fromEntity(Advisor advisor) {
        return new AdvisorDTO(
                advisor.getId(),
                advisor.getEmail(),
                advisor.getFirstName(),
                advisor.getLastName(),
                advisor.getLicenseNumber(),
                advisor.getAssetsUnderManagement(),
                advisor.getClientCount(),
                advisor.getSpecialization(),
                advisor.getStatus()
        );
    }

    public Advisor toEntity() {
        return Advisor.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .licenseNumber(licenseNumber)
                .assetsUnderManagement(assetsUnderManagement)
                .clientCount(clientCount)
                .specialization(specialization)
                .status(status)
                .build();
    }
}
