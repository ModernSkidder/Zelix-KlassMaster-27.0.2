package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMRuntimeException;

import java.util.Collection;
import java.util.Enumeration;
import java.util.Set;

public class UniqueWorkQueue {
    private int head = 0;
    private int tail = 0;
    private int count = 0;
    private Object[] buffer;
    private Set members;

    public UniqueWorkQueue() {
        this(10);
    }

    public UniqueWorkQueue(int index) {
        if (index <= 1) {
            throw new IllegalArgumentException("Queue size must be greater than 1 : " + index);
        }

        this.buffer = new Object[index];
        this.members = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(index));
    }

    public boolean contains(Object context) {
        return this.members.contains(context);
    }

    public boolean isEmpty() {
        return this.count == 0;
    }

    public boolean enqueue(Object context) {
        if (!this.members.add(context)) {
            return false;
        }

        int value = this.buffer.length;
        if (this.count == value) {
            this.grow();
            value = this.buffer.length;
        }

        this.buffer[this.tail] = context;
        this.tail = (this.tail + 1) % value;
        this.count++;
        return true;
    }

    public void enqueueAllElements(Enumeration enumeration) {
        while (enumeration.hasMoreElements()) {
            this.enqueue(enumeration.nextElement());
        }
    }

    public void grow() {
        int value = this.buffer.length;
        Object[] objects = new Object[value * 2];

        for (int i = 0; i < this.count; i++) {
            int bc = (this.head + i) % value;
            objects[i] = this.buffer[bc];
        }

        this.head = 0;
        this.tail = this.count;
        this.buffer = objects;
    }

    @Override
    public int hashCode() {
        int value = 1;
        int value2 = this.buffer.length;

        for (int i = 0; i < this.count; i++) {
            int bd = (this.head + i) % value2;
            value = 31 * value + this.buffer[bd].hashCode();
        }

        return value;
    }

    public void enqueueAll(Collection collection1) {
        for (Object context : collection1) {
            this.enqueue(context);
        }
    }

    @Override
    public boolean equals(Object uniqueWorkQueue) {
        if (uniqueWorkQueue == this) {
            return true;
        }

        if (uniqueWorkQueue instanceof UniqueWorkQueue) {
            UniqueWorkQueue uniqueWorkQueue1 = (UniqueWorkQueue) uniqueWorkQueue;
            if (this.count != uniqueWorkQueue1.count) {
                return false;
            }

            int value = this.buffer.length;
            int value2 = uniqueWorkQueue1.buffer.length;

            for (int i = 0; i < this.count; i++) {
                int bd = (this.head + i) % value;
                int be = (uniqueWorkQueue1.head + i) % value2;
                if (!this.buffer[bd].equals(uniqueWorkQueue1.buffer[be])) {
                    return false;
                }
            }

            return true;
        }
        return false;
    }

    public Object dequeue() {
        if (this.count == 0) {
            throw new ZKMRuntimeException("Empty Queue");
        }

        int value = this.buffer.length;
        Object context = this.buffer[this.head];
        this.head = (this.head + 1) % value;
        this.count--;
        this.members.remove(context);
        return context;
    }

    public int size() {
        return this.count;
    }
}
