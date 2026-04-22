package com.lostintransportation.model.interfaces;

import java.util.List;

public interface Describable
{
    record Attribute(String name, String value) {}
    List<Attribute> describe();
}
