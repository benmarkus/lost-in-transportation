package com.lostintransportation.gateway.commands;

import com.lostintransportation.gateway.commands.interfaces.Tool;

public final class Tools
{
    public static final Tool NONE = new NoneToolCommand();
    public static final Tool BUILD_ROAD = new BuildRoadToolCommand();
    public static final Tool BUILD_STATION = new BuildStationToolCommand();

    private Tools() {}
}
