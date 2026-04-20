package com.lostintransportation.model.components.statemachine;

import com.lostintransportation.model.components.ProductionComponent;

public interface ProductionState
{
    ProductionState adjust(ProductionComponent pComponent);
    String name();
}
