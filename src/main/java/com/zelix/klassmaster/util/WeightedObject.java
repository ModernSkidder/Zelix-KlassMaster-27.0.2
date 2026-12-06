package com.zelix.klassmaster.util;

public class WeightedObject implements Comparable {
    public float weight;
    public Object value;

    public WeightedObject(float weight, Object context) {
        this.weight = weight;
        this.value = context;
    }

    public int compareByWeight(WeightedObject weightedObject1) {
        return Float.compare(this.weight, weightedObject1.weight);
    }

    @Override
    public int compareTo(Object weightedObject) {
        return this.compareByWeight((WeightedObject) weightedObject);
    }
}
