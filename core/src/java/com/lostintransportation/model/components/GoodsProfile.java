package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;

/**
 * A fixed-key map from {@link GoodsType} to a float rate.
 * The set of allowed goods types is determined at construction and cannot be extended.
 */
public final class GoodsProfile implements Serializable
{
    private final EnumMap<GoodsType, Float> rates;

    /**
     * The constructor is vulnerable, since we have no way
     * of null-checking the passed Set argument without breaking
     * domain logic. For this reason, the class has to be made final
     * to avoid finalizer attacks.
     */
    private GoodsProfile(Set<GoodsType> allowedTypes) {
        rates = new EnumMap<>(GoodsType.class);
        for (GoodsType type : allowedTypes) {
            rates.put(type, defaultRateFor(type));
        }
    }

    public static GoodsProfile of(GoodsType... types) {
        return new GoodsProfile(Set.of(types));
    }

    public static GoodsProfile of(Set<GoodsType> types) {
        return new GoodsProfile(types);
    }

    public float get(GoodsType type) {
        if (!rates.containsKey(type)) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + type);
        }
        return rates.get(type);
    }

    public Set<GoodsType> allowedTypes() {
        return Collections.unmodifiableSet(rates.keySet());
    }

    public void setDefaults() {
        for (GoodsType type : rates.keySet()) {
            rates.put(type, defaultRateFor(type));
        }
    }

    public void scaleFromDefaults(float factor) {
        for (GoodsType type : rates.keySet()) {
            rates.put(type, defaultRateFor(type) * factor);
        }
    }

    public void scaleCurrent(float factor) {
        for (GoodsType type : rates.keySet()) {
            rates.put(type, rates.get(type) * factor);
        }
    }

    public Map<GoodsType, Float> asUnmodifiableMap() {
        return Collections.unmodifiableMap(rates);
    }

    private static float defaultRateFor(GoodsType type) {
        return switch (type) {
            case PERSONNEL -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_PERSONNEL;
            case ORE       -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
            case CRUDE_OIL -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_CRUDE_OIL;
            case GRAIN     -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_GRAIN;
            case LIVESTOCK -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_LIVESTOCK;
            case METAL     -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_METAL;
            case PETROL    -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_PETROL;
            case BREAD     -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_BREAD;
            case MEAT      -> GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_MEAT;
        };
    }
}
