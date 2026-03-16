package com.lostintransportation.model;

import com.lostintransportation.model.interfaces.Structure;
import java.util.UUID;

public abstract class EconomySite implements Structure{
    private UUID id;
    private String name;
    // private EconomyComponent econcomponent;
    
    public EconomySite(String name){
        this.id = UUID.randomUUID();
        this.name = name;
    }

    public void tick(){
    }

    public UUID getId(){
        return id;
    }

    public String getName(){
        return name;
    }
}
