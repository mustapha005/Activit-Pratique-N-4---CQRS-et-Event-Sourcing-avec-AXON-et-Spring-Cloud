package com.example.demoevenetourcingcqrsaxon.commands.aggregates;

import com.example.demoevenetourcingcqrsaxon.commands.commands.*;
import com.example.demoevenetourcingcqrsaxon.commands.enums.AccountStatus;
import com.example.demoevenetourcingcqrsaxon.commands.events.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    public AccountAggregate() {
        // Requis par Axon
    }

    // Fonction de décision : création
    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        if (command.getInitialBalance() < 0) {
            throw new IllegalArgumentException("La balance initiale doit être positive");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(), command.getInitialBalance(), command.getCurrency(), AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(command.getId(), AccountStatus.ACTIVATED));
    }

    // Fonctions d'évolution
    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getId();
        this.balance = event.getInitialBalance();
        this.currency = event.getCurrency();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        if (command.getAmount() <= 0) throw new IllegalArgumentException("Le montant doit être positif");
        if (this.status != AccountStatus.ACTIVATED) throw new RuntimeException("Le compte n'est pas activé");
        AggregateLifecycle.apply(new AccountCreditedEvent(command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance += event.getAmount();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        if (command.getAmount() <= 0) throw new IllegalArgumentException("Le montant doit être positif");
        if (this.status != AccountStatus.ACTIVATED) throw new RuntimeException("Le compte n'est pas activé");
        if (this.balance < command.getAmount()) throw new RuntimeException("Solde insuffisant");
        AggregateLifecycle.apply(new AccountDebitedEvent(command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance -= event.getAmount();
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        if (this.status == command.getStatus()) {
            throw new RuntimeException("Le compte est déjà dans cet état");
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(command.getId(), command.getStatus()));
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }
}
