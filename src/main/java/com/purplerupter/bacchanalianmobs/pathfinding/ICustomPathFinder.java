package com.purplerupter.bacchanalianmobs.pathfinding;

public interface ICustomPathFinder extends IPathFinder {

    /*
    Objects
     */

    @Override
    ICustomNodeProcessor getActualNodeProcessor();

    /*
    Digging stuff
     */

    default void enableDigging() { changeDiggingState(true); }
    default void disableDigging() { changeDiggingState(false); }
    void changeDiggingState(final boolean state);
    boolean isDigging();
}