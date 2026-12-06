package com.zelix.klassmaster.util;

import java.util.Stack;

public class ObjectStack {
    public Stack stack = new Stack();

    public Object peekAt(int value) {
        return this.stack.get(this.stack.size() - 1 - value);
    }

    public int size() {
        return this.stack.size();
    }

    public int search(Object context) {
        return this.stack.search(context);
    }

    public Object push(Object context) {
        this.stack.push(context);
        return context;
    }

    public boolean isEmpty() {
        return this.stack.empty();
    }

    public Object pop() {
        return this.stack.pop();
    }

    public Object peek() {
        return this.stack.peek();
    }
}
