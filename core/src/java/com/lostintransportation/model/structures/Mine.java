package com.lostintransportation.model.structures;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Mine extends EconomySite 
{
    private static List<String> namePool = SiteNames.MINE_NAMES;

    public Mine(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL),
            Set.of(GoodsType.PERSONNEL, GoodsType.MEAT, GoodsType.PETROL)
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
