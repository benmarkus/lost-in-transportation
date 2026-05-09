package com.lostintransportation.view.widgets;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public record ToolkitPanelBindings(
    Runnable toggleRoadTool,
    Runnable toggleStationTool,
    Runnable openVehicleShop,
    BooleanSupplier isRoadToolActive,
    BooleanSupplier isStationToolActive
)
{
    public ToolkitPanelBindings {
        toggleRoadTool = Objects.requireNonNull(toggleRoadTool);
        toggleStationTool = Objects.requireNonNull(toggleStationTool);
        openVehicleShop = Objects.requireNonNull(openVehicleShop);
        isRoadToolActive = Objects.requireNonNull(isRoadToolActive);
        isStationToolActive = Objects.requireNonNull(isStationToolActive);
    }
}
