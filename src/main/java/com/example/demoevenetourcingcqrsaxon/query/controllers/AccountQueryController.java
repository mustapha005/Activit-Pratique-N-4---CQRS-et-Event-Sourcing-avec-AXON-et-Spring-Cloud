package com.example.demoevenetourcingcqrsaxon.query.controllers;

import com.example.demoevenetourcingcqrsaxon.query.dto.AccountStatementResponseDTO;
import com.example.demoevenetourcingcqrsaxon.query.entities.Account;
import com.example.demoevenetourcingcqrsaxon.query.entities.AccountOperation;
import com.example.demoevenetourcingcqrsaxon.query.queries.*;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping(path = "/queries/account")
public class AccountQueryController {

    private final QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Account>> getAllAccounts() {
        return queryGateway.query(new GetAllAccountsQuery(), ResponseTypes.multipleInstancesOf(Account.class));
    }

    @GetMapping("/statement/{accountId}")
    public CompletableFuture<AccountStatementResponseDTO> getAccountStatement(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementResponseDTO.class));
    }

    @GetMapping(path = "/watch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch() {
        SubscriptionQueryResult<List<AccountOperation>, AccountOperation> result = queryGateway.subscriptionQuery(
                new WatchEventQuery(),
                ResponseTypes.multipleInstancesOf(AccountOperation.class),
                ResponseTypes.instanceOf(AccountOperation.class));
        return result.updates().doFinally(signal -> result.close());
    }

    @ExceptionHandler(Exception.class)
    public String exceptionHandler(Exception exception) {
        return exception.getMessage();
    }
}
