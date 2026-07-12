package com.The.Phenomenals.TrustGate.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class VendorDTO {
    private String businessName;
    private String handle;
    private String accountNumber;
    private String bankCode;
}
