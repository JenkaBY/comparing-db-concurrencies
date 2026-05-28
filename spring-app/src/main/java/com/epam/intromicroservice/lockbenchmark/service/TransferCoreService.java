package com.epam.intromicroservice.lockbenchmark.service;

import com.epam.intromicroservice.lockbenchmark.domain.Account;
import com.epam.intromicroservice.lockbenchmark.repository.AccountRepository;
import com.epam.intromicroservice.lockbenchmark.support.AccountNotFoundException;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferCoreService {

    private final AccountRepository accountRepository;
    private final IdempotencyService idempotencyService;
    private final EntityManager entityManager;

    public TransferCoreService(AccountRepository accountRepository,
                               IdempotencyService idempotencyService,
                               EntityManager entityManager) {
        this.accountRepository = accountRepository;
        this.idempotencyService = idempotencyService;
        this.entityManager = entityManager;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        transferInternal(fromId, toId, amount, idempotencyKey, false);
    }

    @Transactional
    public void transferWithPessimisticLocks(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        transferInternal(fromId, toId, amount, idempotencyKey, true);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void transferSerializable(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        transferInternal(fromId, toId, amount, idempotencyKey, false);
    }

    private void transferInternal(Long fromId, Long toId, BigDecimal amount, String idempotencyKey, boolean pessimistic) {
        if (!idempotencyService.registerIfAbsent(idempotencyKey)) {
            return;
        }

        Account fromAccount = pessimistic ? loadForUpdate(fromId) : load(fromId);
        Account toAccount = pessimistic ? loadForUpdate(toId) : load(toId);

        fromAccount.debit(amount);
        toAccount.credit(amount);

        entityManager.flush();
    }

    private Account load(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private Account loadForUpdate(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}

