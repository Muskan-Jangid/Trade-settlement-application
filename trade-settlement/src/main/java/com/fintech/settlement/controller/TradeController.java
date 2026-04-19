package com.fintech.settlement.controller;

import com.fintech.settlement.dto.CreateTradeRequest;
import com.fintech.settlement.dto.TradeResponse;
import com.fintech.settlement.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {

    private final SettlementService settlementService;

    /**
     * POST /api/trades
     * Create a new PENDING trade.
     */
    @PostMapping
    public ResponseEntity<TradeResponse> createTrade(@Valid @RequestBody CreateTradeRequest request) {
        TradeResponse response = settlementService.createTrade(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/trades/{id}/settle
     * Attempt to settle a PENDING trade.
     * Returns 200 SETTLED or 422 FAILED (insufficient funds).
     */
    @PostMapping("/{id}/settle")
    public ResponseEntity<TradeResponse> settleTrade(@PathVariable Long id) {
        TradeResponse response = settlementService.settleTrade(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/trades/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TradeResponse> getTrade(@PathVariable Long id) {
        return ResponseEntity.ok(settlementService.getTrade(id));
    }

    /**
     * GET /api/trades
     */
    @GetMapping
    public ResponseEntity<List<TradeResponse>> getAllTrades() {
        return ResponseEntity.ok(settlementService.getAllTrades());
    }
}
