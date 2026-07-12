package com.The.Phenomenals.TrustGate.component;
import com.The.Phenomenals.TrustGate.entity.TransactionStatus;
import com.The.Phenomenals.TrustGate.repo.TransactionRepo;
import com.The.Phenomenals.TrustGate.service.SquadClient;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
@Transactional
public class AutoReleaseRescheduler {
    private final TransactionRepo transactionRepo;
    private final SquadClient squadClient;
@Scheduled(fixedDelay = 120000) // reruns every 2 mins
    public void autoRelease(){
    LocalDateTime now = LocalDateTime.now();

    transactionRepo.findByStatusAndCreatedAtBefore(TransactionStatus.HELD, now.minusMinutes(2))
            .forEach(transaction -> {
                squadClient.transferToVendor(transaction);//the payout
                transaction.setStatus(TransactionStatus.RELEASED);
                transaction.setUpdatedAt(now);
                transactionRepo.save(transaction);
            });
    transactionRepo.findByStatusAndCreatedAtBefore(TransactionStatus.ESCROW, now.minusMinutes(4))
            .forEach(transaction -> {
                squadClient.transferToVendor(transaction);//the payout
                transaction.setStatus(TransactionStatus.RELEASED);
                transaction.setUpdatedAt(now);
                transactionRepo.save(transaction);
            });
}
}
