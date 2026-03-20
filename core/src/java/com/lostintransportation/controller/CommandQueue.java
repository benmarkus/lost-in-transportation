package com.lostintransportation.controller;

import java.util.Queue;
import java.util.ArrayDeque;
import com.lostintransportation.model.interfaces.Command;

/**
 * A queue for buffering commands to be executed during a game tick.
 */
public class CommandQueue{
    private Queue<Command> cQueue;

    /**
     * Constructs an empty CommandQueue
     */
    public CommandQueue(){
        this.cQueue = new ArrayDeque<>();
    }

    public void addCommand(Command command){
        cQueue.add(command);
    }

    public void flush(){
        while (!cQueue.isEmpty()) {
            cQueue.poll().execute();
        }
    }
}