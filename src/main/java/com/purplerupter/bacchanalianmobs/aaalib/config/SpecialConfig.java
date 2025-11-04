package com.purplerupter.bacchanalianmobs.aaalib.config;

public class SpecialConfig {
    private int flags = 0;

    public SpecialConfig() { }

    public SpecialConfig(final EnumSpecialProperty... properties) {
        for (final EnumSpecialProperty property : properties) {
            add(property);
        }
    }

    public void add(final EnumSpecialProperty p) {
        flags |= p.getMask();
    }

    public void remove(final EnumSpecialProperty p) {
        flags &= ~p.getMask();
    }

    public void set(final EnumSpecialProperty... properties) {
        clear();
        for (final EnumSpecialProperty property : properties) {
            add(property);
        }
    }

    public void clear() {
        flags = 0;
    }

    public boolean has(final EnumSpecialProperty p) {
        return (flags & p.getMask()) != 0;
    }

    public int getFlags() {
        return flags;
    }

    public void setFlags(final int flags) {
        this.flags = flags;
    }
}