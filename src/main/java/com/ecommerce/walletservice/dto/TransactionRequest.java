package com.ecommerce.walletservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransactionRequest {

    @NotNull
    private Long userId;

    @NotNull
    @Min(1)
    private Double amount;

    private Long orderId;

    private String description;
}
