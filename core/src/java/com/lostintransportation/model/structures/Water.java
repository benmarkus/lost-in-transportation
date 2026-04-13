package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.Traverser;

public final class Water implements Structure
{
    public Water() {}

    @Override
    public boolean accept(Traverser visitor) {
       return visitor.canTraverseWater(this);
    }
}
