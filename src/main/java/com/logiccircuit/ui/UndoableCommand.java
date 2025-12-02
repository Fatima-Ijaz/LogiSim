package com.logiccircuit.ui;

/**
 * Interface for all undo-able commands in the circuit design application.
 * Implementations must provide both execute and undo capabilities.
 */
public interface UndoableCommand {
    /**
     * Executes the command and applies changes to the circuit.
     */
    void execute();

    /**
     * Undoes the command and reverts changes made by execute().
     */
    void undo();
}



