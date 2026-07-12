package com.The.Phenomenals.TrustGate.service;

import com.The.Phenomenals.TrustGate.dto.*;
import com.The.Phenomenals.TrustGate.entity.*;
import com.The.Phenomenals.TrustGate.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionLogic {
    private final BuyerRepo buyerRepo;
    private final VendorRepo vendorRepo;
    private final TransactionRepo transactionRepo;
    private final ScoreClient score;
    private final SquadClient squad;


    public PaymentAction routePayment(int vendorScore, int buyerScore) {
        if (vendorScore >= 80 && buyerScore >= 80) {
            return PaymentAction.DIRECT;
        }
        if (vendorScore >= 80 && buyerScore >= 50) {
            return PaymentAction.HOLD_24H;
        }
        if (vendorScore >= 50 && buyerScore >= 80) {
            return PaymentAction.ESCROW;
        }
        if (vendorScore >= 50 && buyerScore >= 50) {
            return PaymentAction.ESCROW_NOTIFY;
        } else
            return PaymentAction.BLOCKED;

    }

    private TransactionStatus mapStatus(PaymentAction action) {
        return switch (action) {
            case DIRECT -> TransactionStatus.RELEASED;
            case ESCROW, ESCROW_NOTIFY -> TransactionStatus.ESCROW;
            case HOLD_24H -> TransactionStatus.HELD;
            case BLOCKED -> TransactionStatus.BLOCKED;
        };
    }

    public Map<String, Object> initiate(InitiateRequest request) {
//Adding Vendor to repo
        Vendor vendor = new Vendor();
        vendor.setAccountNumber(request.getAccountNumber());
        vendor.setBusinessName(request.getBusinessName());
        vendor.setHandle(request.getHandle());
        vendor.setBankCode(request.getBankCode());
        vendorRepo.save(vendor);

//Adding Buyer to repo
        Buyer buyer = new Buyer();
        buyer.setFullName(request.getFullName());
        buyer.setPhone(request.getPhone());
        buyer.setLastFourBvn(request.getLastFourBvn());
        buyerRepo.save(buyer);

//DTOs for Scoring
        VendorDTO vendorDTO = new VendorDTO();
        vendorDTO.setAccountNumber(vendor.getAccountNumber());
        vendorDTO.setBusinessName(vendor.getBusinessName());
        vendorDTO.setHandle(vendor.getHandle());
        vendorDTO.setBankCode(vendor.getBankCode());

        BuyerDTO buyerDTO = new BuyerDTO();
        buyerDTO.setFullName(buyer.getFullName());
        buyerDTO.setPhone(buyer.getPhone());
        buyerDTO.setLastFourBvn(buyer.getLastFourBvn());

//Get Scores
        ScoreDTO scoreDTO = score.getScores(vendorDTO, buyerDTO);
        PaymentAction action = routePayment(scoreDTO.getVendorScore(), scoreDTO.getBuyerScore());
        TransactionStatus status = mapStatus(action);

        Transaction trnx = new Transaction();
        trnx.setAmount(request.getAmount());
        trnx.setBuyer(buyer);
        trnx.setVendor(vendor);
        trnx.setAction(action);
        trnx.setCreatedAt(LocalDateTime.now());
        trnx.setUpdatedAt(LocalDateTime.now());
        trnx.setConfirmationToken(UUID.randomUUID().toString());
        trnx.setProductDescription(request.getProductDescription());
        trnx.setStatus(TransactionStatus.INITIATED);

        if (action == PaymentAction.BLOCKED) {
            trnx.setStatus(TransactionStatus.BLOCKED);

            transactionRepo.save(trnx);
            return Map.of("status", "BLOCKED", "message", "Payment Blocked: Fraudulent alert triggered");
        }
        String checkoutUrl = squad.initiatePayment(trnx);
        trnx.setStatus(mapStatus(action));
        transactionRepo.save(trnx);

        if (action == PaymentAction.DIRECT) {
            squad.transferToVendor(trnx);
        }
        Map<String, Object> body = new HashMap<>();
        body.put("transactionId", trnx.getId());
        body.put("action", action);
        body.put("status", trnx.getStatus());
        body.put("checkoutUrl", checkoutUrl);
        body.put("vendorScore", scoreDTO.getVendorScore());
        body.put("buyerScore", scoreDTO.getBuyerScore());
        body.put("confirmationToken", trnx.getConfirmationToken());
        body.put("nip_code", trnx.getVendor().getBankCode());
        body.put("message", "Transaction initiated Successfully");
        return body;
    }

    public Transaction confirmDelivery(String token) {
        Transaction tkn = transactionRepo.findByConfirmationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid Token"));

        if (tkn.getStatus() == TransactionStatus.FROZEN) {
            throw new RuntimeException("Transaction is Disputed, Cannot Confirm");
        }
        squad.transferToVendor(tkn);

        tkn.setStatus(TransactionStatus.RELEASED);
        tkn.setUpdatedAt(LocalDateTime.now());
        return transactionRepo.save(tkn);
    }

    public Transaction Dispute(String id) {
        Transaction trx = transactionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction Not Found"));
        trx.setStatus(TransactionStatus.FROZEN);
        trx.setUpdatedAt(LocalDateTime.now());
        return transactionRepo.save(trx);
    }
    public Transaction resolve(String id){
      Transaction trnx = transactionRepo.findById(id)
                .orElseThrow(()->new RuntimeException("Transaction Not Found"));
      if(trnx.getStatus() != TransactionStatus.FROZEN){
          throw new RuntimeException("Only Frozen Accounts Can Be Resolved");
      }
      squad.transferToVendor(trnx);
      trnx.setStatus(TransactionStatus.RESOLVED);
      trnx.setUpdatedAt(LocalDateTime.now());
      return transactionRepo.save(trnx);
    }

    public Transaction getStatus(String id) {
        return transactionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction Not Found"));
    }
}