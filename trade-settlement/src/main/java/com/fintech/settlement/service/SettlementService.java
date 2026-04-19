package com.fintech.settlement.service;

import com.fintech.settlement.dto.CreateTradeRequest;
import com.fintech.settlement.dto.TradeResponse;
import com.fintech.settlement.entity.Account;
import com.fintech.settlement.entity.Trade;
import com.fintech.settlement.entity.Trade.TradeSide;
import com.fintech.settlement.entity.Trade.TradeStatus;
import com.fintech.settlement.exception.InsufficientFundsException;
import com.fintech.settlement.exception.TradeNotFoundException;
import com.fintech.settlement.repository.AccountRepository;
import com.fintech.settlement.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SettlementService {

    private final TradeRepository    tradeRepo;
    private final AccountRepository  accountRepo;

    // ── Create ────────────────────────────────────────────────────────────────

    @Transactional
    public TradeResponse createTrade(CreateTradeRequest req) {
        // Ensure the account exists before persisting the trade
        accountRepo.findByAccountId(req.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + req.getAccountId()));

        Trade trade = Trade.builder()
                .symbol(req.getSymbol())
                .quantity(req.getQuantity())
                .price(req.getPrice())
                .side(req.getSide())
                .accountId(req.getAccountId())
                .status(TradeStatus.PENDING)
                .build();

        Trade saved = tradeRepo.save(trade);
        log.info("Trade created: id={} symbol={} side={} notional={}",
                saved.getId(), saved.getSymbol(), saved.getSide(), saved.notionalValue());
        return TradeResponse.from(saved);
    }

    // ── Settle ────────────────────────────────────────────────────────────────

    /**
     * Settlement logic:
     *  BUY  → validate balance ≥ notional, debit account
     *  SELL → credit account (proceeds received)
     *  Both → mark trade SETTLED
     *
     * The @Transactional annotation guarantees atomicity:
     * if any step throws, the DB rolls back to its state before this method ran.
     */
    @Transactional
    public TradeResponse settleTrade(Long tradeId) {
        Trade trade = tradeRepo.findById(tradeId)
                .orElseThrow(() -> new TradeNotFoundException(tradeId));

        if (trade.getStatus() != TradeStatus.PENDING) {
            throw new IllegalStateException(
                    "Trade %d is already %s".formatted(tradeId, trade.getStatus()));
        }

        // Pessimistic lock on the account row to prevent race conditions
        Account account = accountRepo.findByAccountId(trade.getAccountId())
                .orElseThrow(() -> new IllegalStateException(
                        "Account not found for trade: " + trade.getAccountId()));

        BigDecimal notional = trade.notionalValue();

        try {
            if (trade.getSide() == TradeSide.BUY) {
                // Validate sufficient funds
                if (!account.hasSufficientFunds(notional)) {
                    throw new InsufficientFundsException(
                            account.getAccountId(), notional, account.getBalance());
                }
                account.debit(notional);
                log.info("BUY settled: account={} debited={} newBalance={}",
                        account.getAccountId(), notional, account.getBalance());

            } else { // SELL
                account.credit(notional);
                log.info("SELL settled: account={} credited={} newBalance={}",
                        account.getAccountId(), notional, account.getBalance());
            }

            trade.setStatus(TradeStatus.SETTLED);
            accountRepo.save(account);

        } catch (InsufficientFundsException e) {
            trade.setStatus(TradeStatus.FAILED);
            tradeRepo.save(trade);
            log.warn("Trade {} FAILED: {}", tradeId, e.getMessage());
            throw e;   // re-throw so the controller returns 422
        }

        Trade settled = tradeRepo.save(trade);
        return TradeResponse.from(settled);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public TradeResponse getTrade(Long id) {
        return TradeResponse.from(
                tradeRepo.findById(id).orElseThrow(() -> new TradeNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public List<TradeResponse> getAllTrades() {
        return tradeRepo.findAll().stream().map(TradeResponse::from).toList();
    }
}
