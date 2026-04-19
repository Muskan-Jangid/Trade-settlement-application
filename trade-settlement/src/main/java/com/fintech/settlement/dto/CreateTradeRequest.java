package com.fintech.settlement.dto;

import com.fintech.settlement.entity.Trade;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateTradeRequest {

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

