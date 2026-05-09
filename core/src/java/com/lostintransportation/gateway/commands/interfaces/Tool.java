package com.lostintransportation.gateway.interfaces;

import com.lostintransportation.gateway.commands.Tools;

public interface Tool
{
    default Tool toggledFrom(Tool currentTool) {
        return this == currentTool ? Tools.NONE : this;
    }
}
