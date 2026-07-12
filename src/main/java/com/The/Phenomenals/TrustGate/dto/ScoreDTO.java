package com.The.Phenomenals.TrustGate.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ScoreDTO {
    private int vendorScore;
    private int buyerScore;
}
