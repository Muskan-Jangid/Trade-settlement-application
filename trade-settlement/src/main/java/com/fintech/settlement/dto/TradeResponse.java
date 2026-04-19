package com.fintech.settlement.dto;

import com.fintech.settlement.entity.Trade;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Builder
public class TradeResponse {
    public Long id;
    public String symbol;
    public Integer quantity;
    public BigDecimal price;
    public BigDecimal notionalValue;
    public Trade.TradeSide side;
    public Trade.TradeStatus status;
    public String accountId;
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

