package com.ecommerce.walletservice.service;

import com.ecommerce.walletservice.dto.TransactionRequest;
import com.ecommerce.walletservice.dto.TransactionResponse;
import com.ecommerce.walletservice.dto.WalletResponse;
import com.ecommerce.walletservice.entity.Transaction;
import com.ecommerce.walletservice.entity.Wallet;
import com.ecommerce.walletservice.repository.TransactionRepository;
import com.ecommerce.walletservice.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletResponse createWallet(Long userId) {
        if (walletRepository.findByUserId(userId).isPresent()) {
            throw new RuntimeException("Wallet already exists");
        }
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(0.0);
        return mapToWalletResponse(walletRepository.save(wallet));
    }

    public WalletResponse getWallet(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return mapToWalletResponse(wallet);
    }

    public TransactionResponse deposit(TransactionRequest request) {
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        double balanceBefore = wallet.getBalance();
        wallet.setBalance(balanceBefore + request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWalletId(wallet.getId());
        transaction.setUserId(request.getUserId());
        transaction.setType("DEPOSIT");
        transaction.setAmount(request.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(wallet.getBalance());
        transaction.setDescription(request.getDescription());
        transactionRepository.save(transaction);

        return mapToTransactionResponse(transaction);
    }

    public TransactionResponse withdraw(TransactionRequest request) {
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }

        double balanceBefore = wallet.getBalance();
        wallet.setBalance(balanceBefore - request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWalletId(wallet.getId());
        transaction.setUserId(request.getUserId());
        transaction.setType("WITHDRAW");
        transaction.setAmount(request.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(wallet.getBalance());
        transaction.setDescription(request.getDescription());
        transactionRepository.save(transaction);

        return mapToTransactionResponse(transaction);
    }

    public TransactionResponse deductForOrder(TransactionRequest request) {
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient wallet balance for order");
        }

        double balanceBefore = wallet.getBalance();
        wallet.setBalance(balanceBefore - request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWalletId(wallet.getId());
        transaction.setUserId(request.getUserId());
        transaction.setOrderId(request.getOrderId());
        transaction.setType("DEDUCT");
        transaction.setAmount(request.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(wallet.getBalance());
        transaction.setDescription("Payment for Order #" + request.getOrderId());
        transactionRepository.save(transaction);

        return mapToTransactionResponse(transaction);
    }

    public TransactionResponse refundForOrder(TransactionRequest request) {
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        double balanceBefore = wallet.getBalance();
        wallet.setBalance(balanceBefore + request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWalletId(wallet.getId());
        transaction.setUserId(request.getUserId());
        transaction.setOrderId(request.getOrderId());
        transaction.setType("REFUND");
        transaction.setAmount(request.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(wallet.getBalance());
        transaction.setDescription("Refund for cancelled Order #" + request.getOrderId());
        transactionRepository.save(transaction);

        return mapToTransactionResponse(transaction);
    }

    public List<TransactionResponse> getTransactionHistory(Long userId) {
        return transactionRepository.findByUserId(userId).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getTransactionsByOrder(Long orderId) {
        return transactionRepository.findByOrderId(orderId).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToTransactionResponse(Transaction t) {
        TransactionResponse response = new TransactionResponse();
        response.setId(t.getId());
        response.setWalletId(t.getWalletId());
        response.setUserId(t.getUserId());
        response.setOrderId(t.getOrderId());
        response.setType(t.getType());
        response.setAmount(t.getAmount());
        response.setBalanceBefore(t.getBalanceBefore());
        response.setBalanceAfter(t.getBalanceAfter());
        response.setDescription(t.getDescription());
        response.setCreatedAt(t.getCreatedAt());
        return response;
    }

    private WalletResponse mapToWalletResponse(Wallet w) {
        WalletResponse response = new WalletResponse();
        response.setId(w.getId());
        response.setUserId(w.getUserId());
        response.setBalance(w.getBalance());
        response.setCreatedAt(w.getCreatedAt());
        response.setUpdatedAt(w.getUpdatedAt());
        return response;
    }
}
