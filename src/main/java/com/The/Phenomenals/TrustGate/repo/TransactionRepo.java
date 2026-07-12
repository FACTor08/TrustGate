package com.The.Phenomenals.TrustGate.repo;

import com.The.Phenomenals.TrustGate.entity.Transaction;
import com.The.Phenomenals.TrustGate.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, String> {
    List<Transaction> findByStatusAndCreatedAtBefore(TransactionStatus status, LocalDateTime date);
    Optional<Transaction> findByConfirmationToken(String token);
}
