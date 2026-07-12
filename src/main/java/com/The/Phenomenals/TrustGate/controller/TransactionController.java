package com.The.Phenomenals.TrustGate.controller;

import com.The.Phenomenals.TrustGate.dto.InitiateRequest;
import com.The.Phenomenals.TrustGate.service.TransactionLogic;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transaction")
@CrossOrigin("*")
public class TransactionController {
    private final TransactionLogic logic;

    @PostMapping("/initiate")
    public ResponseEntity<?> initiateTransaction(@RequestBody InitiateRequest request){
        return ResponseEntity.ok(logic.initiate(request));
    }
    @PostMapping("/confirm/{token}")
    public ResponseEntity<?> confirm(@PathVariable String token){
        return ResponseEntity.ok(logic.confirmDelivery(token));
    }
    @PostMapping("/dispute/{id}")
    public ResponseEntity<?> dispute(@PathVariable String id){
        return ResponseEntity.ok(logic.Dispute(id));
    }
    @PostMapping("/resolve/{id}")
    public ResponseEntity<?> resolve(@PathVariable String id){
        return ResponseEntity.ok(logic.resolve(id));
    }
    @GetMapping("/{id}/status")
    public ResponseEntity<?> status(@PathVariable String id){
        return ResponseEntity.ok(logic.getStatus(id));
    }
}
