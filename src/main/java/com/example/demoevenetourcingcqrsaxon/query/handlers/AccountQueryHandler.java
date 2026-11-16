package com.example.demoevenetourcingcqrsaxon.query.handlers;

import com.example.demoevenetourcingcqrsaxon.query.dto.AccountStatementResponseDTO;
import com.example.demoevenetourcingcqrsaxon.query.entities.Account;
import com.example.demoevenetourcingcqrsaxon.query.entities.AccountOperation;
import com.example.demoevenetourcingcqrsaxon.query.queries.*;
import com.example.demoevenetourcingcqrsaxon.query.repositories.*;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    public AccountQueryHandler(AccountRepository accountRepository, AccountOperationRepository operationRepository) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatementResponseDTO on(GetAccountStatementQuery query) {
        Account account = accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));
        List<AccountOperation> operations = operationRepository.findByAccountId(query.getAccountId());
        return new AccountStatementResponseDTO(account, operations);
    }

    // Etat initial de la subscription query (les mises à jour viennent du QueryUpdateEmitter)
    @QueryHandler
    public List<AccountOperation> on(WatchEventQuery query) {
        return operationRepository.findAll();
    }
}
