package com.ecommerce.walletservice.repository;

import com.ecommerce.walletservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(Long userId);
    List<Transaction> findByWalletId(Long walletId);
    List<Transaction> findByOrderId(Long orderId);
    List<Transaction> findByType(String type);
}
