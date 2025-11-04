package com.purplerupter.bacchanalianmobs.content.items.difficulty;

import com.purplerupter.bacchanalianmobs.content.items.constructor.DifficultyChanger;

public class WealHeart extends DifficultyChanger {

    public static final String registryName = "weal_heart";

    public WealHeart() {
        super(registryName);
    }

    @Override
    public Mode changerMode() {
        return Mode.INCREASE;
    }

    @Override
    public double amount() {
        return 0;
    }
}
