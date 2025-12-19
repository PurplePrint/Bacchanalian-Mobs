package com.purplerupter.bacchanalianmobs.pathfinding;

public interface ICustomNodeProcessor extends INodeProcessor {

    /*
    Async stuff
     */

    void changeAsyncState(final boolean state);
    boolean isAsync();

    /*
    Digging stuff
     */

    default void enableDigging() { changeDiggingState(true); }
    default void disableDigging() { changeDiggingState(false); }
    void changeDiggingState(final boolean state);

    boolean isDigging();
}