package com.The.Phenomenals.TrustGate.repo;

import com.The.Phenomenals.TrustGate.entity.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BuyerRepo extends JpaRepository<Buyer, Long> {
}
