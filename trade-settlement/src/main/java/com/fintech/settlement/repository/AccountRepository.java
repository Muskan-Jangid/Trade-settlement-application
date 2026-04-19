package com.fintech.settlement.repository;

import com.fintech.settlement.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /** Pessimistic write lock — prevents concurrent balance modifications */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findByAccountId(String accountId);
}
