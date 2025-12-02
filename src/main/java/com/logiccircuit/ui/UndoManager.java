package com.logiccircuit.ui;

import java.util.Deque;
import java.util.ArrayDeque;

/**
 * Singleton manager for tracking and managing undo/redo operations in the
 * circuit editor. Maintains separate stacks for undo and redo commands to
 * allow reversing and re-applying user actions.
 */
public class UndoManager {
    private static final UndoManager INSTANCE = new UndoManager();
    private Deque<UndoableCommand> undoStack = new ArrayDeque<>();
    private Deque<UndoableCommand> redoStack = new ArrayDeque<>();

    /**
     * Private constructor ensures singleton pattern.
     */
    private UndoManager() {
    }

    /**
     * Returns the singleton instance of the UndoManager.
     *
     * @return the shared UndoManager instance
     */
    public static UndoManager getInstance() {
        return INSTANCE;
    }

    /**
     * Executes a command and adds it to the undo stack. Clears the redo stack.
     *
     * @param cmd the command to execute
     */
    public void executeCommand(UndoableCommand cmd) {
        if (cmd == null)
            return;
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void undo() {
        if (undoStack.isEmpty())
            return;
        UndoableCommand cmd = undoStack.pop();
        try {
            cmd.undo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        redoStack.push(cmd);
    }

    public void redo() {
        if (redoStack.isEmpty())
            return;
        UndoableCommand cmd = redoStack.pop();
        try {
            cmd.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
        undoStack.push(cmd);
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}



