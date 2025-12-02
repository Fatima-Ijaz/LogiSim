package com.logiccircuit.ui.commands;

import com.logiccircuit.ui.UndoableCommand;
import com.logiccircuit.business.entities.Switch;
import com.logiccircuit.ui.components.SwitchNode;

/**
 * Command to toggle a switch component state. Updates both the business model
 * and the visual representation. Supports undo by reverting to the previous state.
 */
public class ToggleSwitchCommand implements UndoableCommand {
    private Switch model;
    private SwitchNode view;
    private boolean previous;
    private boolean next;

    /**
     * Constructs a command to toggle a switch.
     *
     * @param model the business switch entity
     * @param view the visual switch node
     * @param next the new state for the switch
     */
    public ToggleSwitchCommand(Switch model, SwitchNode view, boolean next) {
        this.model = model;
        this.view = view;
        this.previous = model != null ? model.getState() : false;
        this.next = next;
    }

    @Override
    public void execute() {
        if (model != null)
            model.setState(next);
        if (view != null)
            view.setOn(next);
    }

    @Override
    public void undo() {
        if (model != null)
            model.setState(previous);
        if (view != null)
            view.setOn(previous);
    }
}



