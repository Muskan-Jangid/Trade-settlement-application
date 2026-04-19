package com.fintech.settlement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String symbol;           // e.g. "AAPL", "BTC-USD"

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private TradeSide side;          // BUY | SELL

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private TradeStatus status = TradeStatus.PENDING;

    /** Account this trade belongs to */
    @Column(nullable = false)
    private String accountId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── Convenience ──────────────────────────────────────────────────────────

    /** Total notional value: price × quantity */
    public BigDecimal notionalValue() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    // ── Enums ────────────────────────────────────────────────────────────────

    public enum TradeSide   { BUY, SELL }
    public enum TradeStatus { PENDING, SETTLED, FAILED }
}
