package com.lostintransportation.model.interfaces;

public sealed interface CommandResult permits CommandResult.Success, CommandResult.Failure 
{
    record Success()                implements CommandResult {}
    record Failure(String reason)   implements CommandResult {}
}

