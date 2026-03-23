package com.lostintransportation.model.enums;

import com.lostintransportation.config.GameSettings;

public enum GoodsType
{
    PERSONNEL,
    ORE,
    CRUDE_OIL,
    GRAIN,
    LIVESTOCK,
    METAL,
    PETROL,
    BREAD,
    MEAT;

    public int baseValue() {
        return switch (this) {
            case PERSONNEL -> GameSettings.GOODS_BASE_VALUE_PERSONNEL;
            case ORE       -> GameSettings.GOODS_BASE_VALUE_ORE;
            case CRUDE_OIL -> GameSettings.GOODS_BASE_VALUE_CRUDE_OIL;
            case GRAIN     -> GameSettings.GOODS_BASE_VALUE_GRAIN;
            case LIVESTOCK -> GameSettings.GOODS_BASE_VALUE_LIVESTOCK;
            case METAL     -> GameSettings.GOODS_BASE_VALUE_METAL;
            case PETROL    -> GameSettings.GOODS_BASE_VALUE_PETROL;
            case BREAD     -> GameSettings.GOODS_BASE_VALUE_BREAD;
            case MEAT      -> GameSettings.GOODS_BASE_VALUE_MEAT;
        };
    }
}
