package com.example.demoevenetourcingcqrsaxon.query.dto;

import com.example.demoevenetourcingcqrsaxon.query.entities.Account;
import com.example.demoevenetourcingcqrsaxon.query.entities.AccountOperation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountStatementResponseDTO {
    private Account account;
    private List<AccountOperation> operations;
}
