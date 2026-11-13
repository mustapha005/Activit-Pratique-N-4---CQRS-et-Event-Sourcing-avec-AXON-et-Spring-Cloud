package com.example.demoevenetourcingcqrsaxon.commands.events;

import com.example.demoevenetourcingcqrsaxon.commands.enums.AccountStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AccountActivatedEvent extends BaseEvent<String> {
    private AccountStatus status;

    public AccountActivatedEvent(String id, AccountStatus status) {
        super(id);
        this.status = status;
    }
}
