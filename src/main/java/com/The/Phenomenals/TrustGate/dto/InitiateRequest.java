package com.The.Phenomenals.TrustGate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class InitiateRequest {
    private String businessName;
    private String handle;
    private String accountNumber;
    private String fullName;
    private String phone;
    @Max(4)
    @Min(4)
    private String lastFourBvn;
    private BigDecimal amount;
    private String productDescription;
    @Size(min = 6, max = 6)
    private String bankCode;
}
