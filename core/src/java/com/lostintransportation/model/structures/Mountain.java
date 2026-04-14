package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Mountain implements Structure
{
    public Mountain() {}

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
