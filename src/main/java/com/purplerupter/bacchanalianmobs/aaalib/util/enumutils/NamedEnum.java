package com.purplerupter.bacchanalianmobs.aaalib.util.enumutils;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;

public interface NamedEnum {
    String getActualName();

    default char getActualName_Char() {
        if (this.getActualName().length() != 1) {
            System.err.println("========  ========  ========");
            System.err.println("Error from " + this.getClass().getSimpleName() + ": Length of the actual name is not 1");
            System.err.println("========  ========  ========");
            Crash.crashGame();
        }
        return this.getActualName().charAt(0);
    }
}