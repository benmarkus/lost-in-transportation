package com.lostintransportation.model.components;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GoodsProfileTest {

    @Test
    void get_returnsDefaultRateInitially() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.ORE);
        assertEquals(GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE, profile.get(GoodsType.ORE));
    }

    @Test
    void get_throwsForDisallowedType() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.ORE);
        assertThrows(IllegalArgumentException.class, () -> profile.get(GoodsType.GRAIN));
    }

    @Test
    void setDefaults_setsRatesFromGameSettings() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.ORE);
        profile.setDefaults();
        assertEquals(GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE, profile.get(GoodsType.ORE));
    }

    @Test
    void scaleFromDefaults_scalesRatesByFactor() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.ORE);
        profile.scaleFromDefaults(0.5f);
        assertEquals(GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE * 0.5f, profile.get(GoodsType.ORE), 0.001f);
    }

    @Test
    void scaleFromDefaults_zeroFactorGivesZeroRate() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.GRAIN);
        profile.scaleFromDefaults(0f);
        assertEquals(0f, profile.get(GoodsType.GRAIN));
    }

    @Test
    void allowedTypes_returnsConstructedTypes() {
        Set<GoodsType> types = Set.of(GoodsType.ORE, GoodsType.METAL, GoodsType.GRAIN);
        GoodsProfile profile = GoodsProfile.of(types);
        assertEquals(types, profile.allowedTypes());
    }

    @Test
    void allowedTypes_isUnmodifiable() {
        GoodsProfile profile = GoodsProfile.of(GoodsType.ORE);
        assertThrows(UnsupportedOperationException.class,
            () -> profile.allowedTypes().add(GoodsType.GRAIN));
    }
}
