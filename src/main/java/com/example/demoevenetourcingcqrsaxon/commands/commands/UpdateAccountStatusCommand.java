package com.example.demoevenetourcingcqrsaxon.commands.commands;

import com.example.demoevenetourcingcqrsaxon.commands.enums.AccountStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateAccountStatusCommand extends BaseCommand<String> {
    private AccountStatus status;

    public UpdateAccountStatusCommand(String id, AccountStatus status) {
        super(id);
        this.status = status;
    }
}
