package com.example.demoevenetourcingcqrsaxon.commands.dto;

import com.example.demoevenetourcingcqrsaxon.commands.enums.AccountStatus;
import lombok.Data;

@Data
public class UpdateAccountStatusRequestDTO {
    private String accountId;
    private AccountStatus status;
}
