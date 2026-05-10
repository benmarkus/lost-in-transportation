package com.lostintransportation.gateway.handlers;

import java.util.HashMap;
import java.util.Map;

import com.lostintransportation.gateway.commands.Tools;
import com.lostintransportation.gateway.commands.interfaces.Tool;
import com.lostintransportation.gateway.handlers.interfaces.ToolHandler;
import com.lostintransportation.model.Tile;

/**
 * Dispatches tile interactions to the handler implementation of the active tool.
 */
public class ToolCommandDispatcher
{
    private final Map<Tool, ToolHandler> handlers = new HashMap<>();

    public ToolCommandDispatcher(Map<Tool, ToolHandler> toolHandlers) {
        if (toolHandlers != null) {
            handlers.putAll(toolHandlers);
        }
    }

    public void dispatch(Tool activeTool, Tile tile) {
        Tool resolvedTool = activeTool == null ? Tools.NONE : activeTool;
        ToolHandler handler = handlers.get(resolvedTool);
        if (handler != null) {
            handler.handle(tile);
        }
    }
}
