package com.palm3.createutils.foundation;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

// Selects any enum values in ordinal sequence.

public class EnumSelector<E extends Enum<E>> {
    private final List<E> values = new ArrayList<>();
    private int currentValue;

    public EnumSelector(Class<E> enumClass, Enum<E> initialValue) {
        this.values.addAll(EnumSet.allOf(enumClass));
        currentValue = initialValue.ordinal();
    }

    public EnumSelector(Class<E> enumClass) {
        this.values.addAll(EnumSet.allOf(enumClass));
        currentValue = 0;
    }

    public Enum<E> getCurrent() {
        return values.get(currentValue);
    }

    public Enum<E> getNext() {
        currentValue++;
        if (currentValue >= values.size())
            currentValue = 0;
        return values.get(currentValue);
    }

    public void set(Enum<E> value) {
        currentValue = value.ordinal();
    }
}
