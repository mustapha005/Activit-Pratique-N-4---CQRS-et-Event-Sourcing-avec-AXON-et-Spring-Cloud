package com.example.demoevenetourcingcqrsaxon.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseCommand<T> {
    @TargetAggregateIdentifier
    private T id;
}
