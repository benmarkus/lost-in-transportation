package com.lostintransportation.model.structures;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Factory extends EconomySite 
{
    private static List<String> namePool = SiteNames.FACTORY_NAMES;

    public Factory(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.METAL, GoodsType.PETROL),
            Set.of(GoodsType.PERSONNEL, GoodsType.ORE, GoodsType.CRUDE_OIL)
        );
    }

    public static String randomName() {
        return namePool.get(ThreadLocalRandom.current().nextInt(namePool.size()));
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
