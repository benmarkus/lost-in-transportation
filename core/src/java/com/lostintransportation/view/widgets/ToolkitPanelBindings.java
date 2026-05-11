package com.lostintransportation.view.widgets;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public record ToolkitPanelBindings(
    Runnable selectRoadTool,
    Runnable selectStationTool,
    Runnable openVehicleShop,
    BooleanSupplier isRoadToolActive,
    BooleanSupplier isStationToolActive
)
{
    public ToolkitPanelBindings {
        selectRoadTool = Objects.requireNonNull(selectRoadTool);
        selectStationTool = Objects.requireNonNull(selectStationTool);
        openVehicleShop = Objects.requireNonNull(openVehicleShop);
        isRoadToolActive = Objects.requireNonNull(isRoadToolActive);
        isStationToolActive = Objects.requireNonNull(isStationToolActive);
    }
}
