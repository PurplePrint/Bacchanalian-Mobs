package com.purplerupter.bacchanalianmobs.aaalib.systems.sequences;

import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;

import java.io.File;

public class SequencesConfigHandler extends PurpleConfigHandler {

    private static SequencesConfigHandler HANDLER;

    public static final String configFileName = "Sequences.json";

    public SequencesConfigHandler(final File configDir) {
        super(configDir, configFileName);
    }

    public static void setInstance(final File configDir) {
        setInstance(new SequencesConfigHandler(configDir));
    }

    public static void setInstance(final SequencesConfigHandler handler) {
        HANDLER = handler;
    }


    //
}