package com.fintech.settlement.dto;

import com.fintech.settlement.entity.Trade;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// ── Inbound ──────────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class CreateTradeRequest {

    @NotBlank(message = "symbol is required")
    @Size(max = 10)
    public String symbol;

    @NotNull @Min(1)
    public Integer quantity;

    @NotNull @DecimalMin("0.0001")
    public BigDecimal price;

    @NotNull
    public Trade.TradeSide side;

    @NotBlank(message = "accountId is required")
    public String accountId;
}

// ── Outbound ─────────────────────────────────────────────────────────────────

@Getter @Builder
class TradeResponse {
    public Long          id;
    public String        symbol;
    public Integer       quantity;
    public BigDecimal    price;
    public BigDecimal    notionalValue;
    public Trade.TradeSide   side;
    public Trade.TradeStatus status;
    public String        accountId;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public static TradeResponse from(Trade t) {
        return TradeResponse.builder()
                .id(t.getId())
                .symbol(t.getSymbol())
                .quantity(t.getQuantity())
                .price(t.getPrice())
                .notionalValue(t.notionalValue())
                .side(t.getSide())
                .status(t.getStatus())
                .accountId(t.getAccountId())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}

// ── Error ─────────────────────────────────────────────────────────────────────

@Getter @AllArgsConstructor
class ErrorResponse {
    public String error;
    public String message;
    public LocalDateTime timestamp;
}
