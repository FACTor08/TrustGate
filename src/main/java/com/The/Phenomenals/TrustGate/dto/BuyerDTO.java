package com.The.Phenomenals.TrustGate.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class BuyerDTO {
        private String fullName;
        private String phone;
        private String lastFourBvn;
    }

