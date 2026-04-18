package com.ecommerce.walletservice.controller;

import com.ecommerce.walletservice.dto.TransactionRequest;
import com.ecommerce.walletservice.dto.TransactionResponse;
import com.ecommerce.walletservice.dto.WalletResponse;
import com.ecommerce.walletservice.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/create/{userId}")
    public ResponseEntity<WalletResponse> createWallet(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.createWallet(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getWallet(userId));
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(walletService.deposit(request));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(walletService.withdraw(request));
    }

    @PostMapping("/deduct")
    public ResponseEntity<TransactionResponse> deductForOrder(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(walletService.deductForOrder(request));
    }

    @PostMapping("/refund")
    public ResponseEntity<TransactionResponse> refundForOrder(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(walletService.refundForOrder(request));
    }

    @GetMapping("/transactions/{userId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getTransactionHistory(userId));
    }

    @GetMapping("/transactions/order/{orderId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(walletService.getTransactionsByOrder(orderId));
    }
}
