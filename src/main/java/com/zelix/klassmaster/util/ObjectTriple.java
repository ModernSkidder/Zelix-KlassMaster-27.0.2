package com.zelix.klassmaster.util;

public class ObjectTriple {
    public Object first;
    public Object second;
    public Object third;

    public ObjectTriple(Object context, Object context2, Object context3) {
        this.first = context;
        this.second = context2;
        this.third = context3;
    }

    public Object getSecond() {
        return this.second;
    }

    @Override
    public int hashCode() {
        int value = 0;
        if (this.first != null) {
            value = 0 ^ this.first.hashCode();
        }

        Object context;
        if (this.second != null) {
            value ^= this.second.hashCode();
            context = this.third;
        } else {
            context = this.third;
        }

        if (context != null) {
            value ^= this.third.hashCode();
        }

        return value;
    }

    public Object getThird() {
        return this.third;
    }

    public Object setAt(Object context, int value) {
        Object context2;
        switch (value) {
            case 0:
                context2 = this.first;
                this.first = context;
                break;
            case 1:
                context2 = this.second;
                this.second = context;
                break;
            case 2:
                context2 = this.third;
                this.third = context;
                break;
            default:
                throw new IllegalArgumentException("Index must be between 0 and 1 inclusive : " + value);
        }

        return context2;
    }

    public Object setSecond(Object context) {
        Object context2 = this.second;
        this.second = context;
        return context2;
    }

    public Object getAt(int value) {
        switch (value) {
            case 0:
                return this.first;
            case 1:
                return this.second;
            case 2:
                return this.third;
            default:
                throw new IllegalArgumentException("Index must be between 0 and 1 inclusive : " + value);
        }
    }

    @Override
    public boolean equals(Object objectTriple) {
        if (!(objectTriple instanceof ObjectTriple)) {
            return false;
        }

        ObjectTriple objectTriple1 = (ObjectTriple) objectTriple;
        return (this.first == null && objectTriple1.first == null || this.first != null && objectTriple1.first != null && this.first.equals(objectTriple1.first))
                && (
                this.second == null && objectTriple1.second == null
                        || this.second != null && objectTriple1.second != null && this.second.equals(objectTriple1.second)
        )
                && (this.third == null && objectTriple1.third == null || this.third != null && objectTriple1.third != null && this.third.equals(objectTriple1.third));
    }

    public Object setThird(Object context) {
        Object context2 = this.third;
        this.third = context;
        return context2;
    }

    public Object getFirst() {
        return this.first;
    }
}
