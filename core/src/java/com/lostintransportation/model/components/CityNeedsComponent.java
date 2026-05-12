package com.lostintransportation.model.components;

import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.config.GameSettings;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class CityNeedsComponent implements Serializable {
    private Map<GoodsType, Double> baseNeeds;
    private Map<GoodsType, Double> currentNeeds;
    private GoodsType mainGood;
    private double mainStartValue;
    private int tickCounter;

    public CityNeedsComponent(){
        this.baseNeeds = new HashMap<>();
        this.currentNeeds = new HashMap<>();

        List<GoodsType> goods = new ArrayList<>(Arrays.asList(
            GoodsType.BREAD, 
            GoodsType.MEAT, 
            GoodsType.METAL, 
            GoodsType.PETROL
        ));
        Collections.shuffle(goods);

        for(int i = 0; i < 4; i++){
            GoodsType good = goods.get(i);

            double needValue = (i < 2) ? GameSettings.CITY_NEED_LOW_PRIO : GameSettings.CITY_NEED_HIGH_PRIO;

            this.baseNeeds.put(good, needValue);
            this.currentNeeds.put(good, needValue);
        }
        newMainGood();

        this.tickCounter = 0;
    }
    

    public void calculateNeedValues(){
        tickCounter++;

        if(tickCounter % 480 == 0) newMainGood();
        if(tickCounter % 56 == 0) adjustWeeklyNeed();

        adjustMainNeed();
    }

    public void adjustWeeklyNeed(){
        for(GoodsType good : baseNeeds.keySet()){
            if(good != mainGood){
                double base = baseNeeds.get(good);
                double current = currentNeeds.get(good);

                if(current <= base) currentNeeds.put(good, current + ThreadLocalRandom.current().nextDouble(1.0, 5.0));
                if(current > base) currentNeeds.put(good, current - ThreadLocalRandom.current().nextDouble(1.0, 5.0));
            }
        }
    }

    public void adjustMainNeed(){
        int progress = tickCounter % 480;
        if(progress > 112) return;

        double logistic_function = 1.0 / (1.0 + Math.exp(-0.075 * (progress - 56)));

        double start = mainStartValue;
        double end = GameSettings.CITY_NEED_MAIN;

        currentNeeds.put(mainGood, start + (end - start) * logistic_function);
    }

    public void newMainGood(){
        List<GoodsType> goods = new ArrayList<>(baseNeeds.keySet());
        goods.remove(mainGood);
        this.mainGood = goods.get(ThreadLocalRandom.current().nextInt(goods.size()));
        this.mainStartValue = currentNeeds.get(mainGood);
    }

    public void onDelivery(GoodsType goodsType, int amount){
        if(!currentNeeds.containsKey(goodsType)) return;
        double newNeed = currentNeeds.get(goodsType) - amount * 0.05;
        currentNeeds.put(goodsType, Math.max(baseNeeds.get(goodsType), newNeed));
    }

    public double getBaseNeed(GoodsType goodsType){
        return baseNeeds.get(goodsType);
    }

    public double getCurrentNeed(GoodsType goodsType){
        return currentNeeds.get(goodsType);
    }
}
