package com.lostintransportation.model.structures;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Farm extends EconomySite 
{
    private static List<String> namePool = SiteNames.FARM_NAMES;

    public Farm(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.GRAIN, GoodsType.LIVESTOCK),
            Set.of(GoodsType.PERSONNEL, GoodsType.BREAD, GoodsType.METAL)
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
