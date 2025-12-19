package com.purplerupter.bacchanalianmobs.content.items.constructor;

public abstract class DifficultyChanger extends BacchanalianItemTemplate {
    public DifficultyChanger(String registryName) {
        super(registryName);
    }

    protected abstract DifficultyChanger.Mode changerMode();
    protected abstract double amount();

    public enum Mode {
        INCREASE,
        DECREASE
    }
}
