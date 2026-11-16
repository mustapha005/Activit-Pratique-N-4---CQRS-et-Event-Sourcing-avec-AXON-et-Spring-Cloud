package com.example.demoevenetourcingcqrsaxon.query.handlers;

import com.example.demoevenetourcingcqrsaxon.commands.events.*;
import com.example.demoevenetourcingcqrsaxon.query.entities.*;
import com.example.demoevenetourcingcqrsaxon.query.queries.WatchEventQuery;
import com.example.demoevenetourcingcqrsaxon.query.repositories.*;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Slf4j
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository,
                               AccountOperationRepository accountOperationRepository,
                               QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, @Timestamp Instant timestamp) {
        log.info("AccountCreatedEvent received");
        Account account = Account.builder()
                .id(event.getId())
                .balance(event.getInitialBalance())
                .currency(event.getCurrency())
                .status(event.getStatus())
                .createdAt(timestamp)
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("AccountActivatedEvent received");
        accountRepository.findById(event.getId()).ifPresent(account -> {
            account.setStatus(event.getStatus());
            accountRepository.save(account);
        });
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("AccountStatusUpdatedEvent received");
        accountRepository.findById(event.getId()).ifPresent(account -> {
            account.setStatus(event.getStatus());
            accountRepository.save(account);
        });
    }

    @EventHandler
    public void on(AccountCreditedEvent event, @Timestamp Instant timestamp) {
        log.info("AccountCreditedEvent received");
        accountRepository.findById(event.getId()).ifPresent(account -> {
            AccountOperation operation = accountOperationRepository.save(AccountOperation.builder()
                    .timestamp(timestamp)
                    .amount(event.getAmount())
                    .currency(event.getCurrency())
                    .type(OperationType.CREDIT)
                    .account(account)
                    .build());
            account.setBalance(account.getBalance() + event.getAmount());
            accountRepository.save(account);
            queryUpdateEmitter.emit(WatchEventQuery.class, q -> true, operation);
        });
    }

    @EventHandler
    public void on(AccountDebitedEvent event, @Timestamp Instant timestamp) {
        log.info("AccountDebitedEvent received");
        accountRepository.findById(event.getId()).ifPresent(account -> {
            AccountOperation operation = accountOperationRepository.save(AccountOperation.builder()
                    .timestamp(timestamp)
                    .amount(event.getAmount())
                    .currency(event.getCurrency())
                    .type(OperationType.DEBIT)
                    .account(account)
                    .build());
            account.setBalance(account.getBalance() - event.getAmount());
            accountRepository.save(account);
            queryUpdateEmitter.emit(WatchEventQuery.class, q -> true, operation);
        });
    }
}
