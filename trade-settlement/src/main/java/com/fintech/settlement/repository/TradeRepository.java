package com.fintech.settlement.repository;

import com.fintech.settlement.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByAccountId(String accountId);
    List<Trade> findByStatus(Trade.TradeStatus status);
}
