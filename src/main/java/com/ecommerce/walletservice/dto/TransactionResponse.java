package com.ecommerce.walletservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    private Long id;
    private Long walletId;
    private Long userId;
    private Long orderId;
    private String type;
    private Double amount;
    private Double balanceBefore;
    private Double balanceAfter;
    private String description;
    private LocalDateTime createdAt;
}
