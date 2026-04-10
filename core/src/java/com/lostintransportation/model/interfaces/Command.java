package com.lostintransportation.model.interfaces;

/**
 * Represents a command that can be executed.
 * Implements the Command design pattern to encapsulate actions as objects.
 */
public interface Command
{
    /**
     * Executes the command logic.
     */
    CommandResult execute();
}
