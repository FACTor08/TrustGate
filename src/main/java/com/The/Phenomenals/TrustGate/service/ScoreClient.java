        package com.The.Phenomenals.TrustGate.service;


        import com.The.Phenomenals.TrustGate.dto.BuyerDTO;
        import com.The.Phenomenals.TrustGate.dto.ScoreDTO;
        import com.The.Phenomenals.TrustGate.dto.VendorDTO;
        import lombok.RequiredArgsConstructor;
        import org.springframework.stereotype.Service;
        import org.springframework.web.client.RestTemplate;

        import java.util.HashMap;
        import java.util.Map;

        @Service
        @RequiredArgsConstructor
        public class ScoreClient {
            private final RestTemplate restTemplate;

            public ScoreDTO getScores(VendorDTO vendor, BuyerDTO buyer){
                Map<String, String> body = new HashMap<>();
                        body.put("vendorHandle", vendor.getHandle());
                        body.put("vendorAccountNumber", vendor.getAccountNumber());
                        body.put("vendorBusinessName", vendor.getBusinessName());
                        body.put("buyerFullName", buyer.getFullName());
                        body.put("buyerPhone", buyer.getPhone());
                        body.put("buyerLastFourBvn", buyer.getLastFourBvn());

                    return restTemplate.patchForObject("http://localhost:8081/score",body,ScoreDTO.class);
            }
        }
