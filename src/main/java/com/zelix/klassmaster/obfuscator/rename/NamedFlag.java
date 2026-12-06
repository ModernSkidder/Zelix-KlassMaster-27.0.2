package com.zelix.klassmaster.obfuscator.rename;

public class NamedFlag {
    public String name;
    public boolean blocked;

    public NamedFlag(String text, boolean flag) {
        this.name = text;
        this.blocked = true;
    }

    public NamedFlag(String text) {
        this.name = text;
    }

    public void setBlocked() {
        this.blocked = true;
    }

    public String getName() {
        return this.name;
    }

    public boolean isBlocked() {
        return this.blocked;
    }
}
