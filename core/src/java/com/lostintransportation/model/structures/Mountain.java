package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.Traverser;

public final class Mountain implements Structure
{
    public Mountain() {}

    @Override
    public boolean accept(Traverser visitor) {
        return visitor.canTraverseMountain(this);
    }
}
