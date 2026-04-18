package com.ecommerce.walletservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WalletResponse {
    private Long id;
    private Long userId;
    private Double balance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
