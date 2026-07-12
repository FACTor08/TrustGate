package com.The.Phenomenals.TrustGate.service;

import com.The.Phenomenals.TrustGate.entity.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Transactional
public class SquadClient {
    private final RestTemplate restTemplate;
    private String secretKey = "sandbox_sk_8415b354899459e5e9ab763552cc19f74f1b797a558b";
    private String baseUrl = "https://sandbox-api-d.squadco.com";

    public String initiatePayment(Transaction trx){
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization","Bearer " + secretKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("email", trx.getBuyer().getPhone() + "@trustgate.com");
        body.put("amount",trx.getAmount().multiply(BigDecimal.valueOf(100)).intValue()); //convert to kobo
        body.put("currency","NGN");
        body.put("initiate_type", "inline");
        body.put("transaction_ref", String.valueOf(trx.getId()));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body,headers);
        Map response = restTemplate.postForObject(baseUrl + "/transaction/initiate", request, Map.class);

        Map data = (Map) response.get("data");
        return (String) data.get("checkout_url");//return to frontend so buyer can pay
    }

    public void transferToVendor(Transaction trx){
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization","Bearer " + secretKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("transaction_reference", "MERCHANTID_" + trx.getId());
        body.put("amount", trx.getAmount().multiply(BigDecimal.valueOf(100)).intValue());
        body.put("account_number", trx.getVendor().getAccountNumber());
        body.put("account_name", trx.getVendor().getBusinessName());
        body.put("currency_id", "NGN");
        body.put("remark", "TrustGate payout - " + trx.getId());
        body.put("bank_code", trx.getVendor().getBankCode()); // ← add this

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        restTemplate.postForObject(baseUrl + "/payout/transfer", request, Map.class);
    }
}
