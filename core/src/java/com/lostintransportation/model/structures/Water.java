package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Water implements Structure
{
    public Water() {}

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
