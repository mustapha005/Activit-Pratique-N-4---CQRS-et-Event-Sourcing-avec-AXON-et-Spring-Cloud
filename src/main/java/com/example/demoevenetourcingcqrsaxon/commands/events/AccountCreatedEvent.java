package com.example.demoevenetourcingcqrsaxon.commands.events;

import com.example.demoevenetourcingcqrsaxon.commands.enums.AccountStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AccountCreatedEvent extends BaseEvent<String> {
    private double initialBalance;
    private String currency;
    private AccountStatus status;

    public AccountCreatedEvent(String id, double initialBalance, String currency, AccountStatus status) {
        super(id);
        this.initialBalance = initialBalance;
        this.currency = currency;
        this.status = status;
    }
}
