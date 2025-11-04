package com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig;

import com.purplerupter.bacchanalianmobs.ConfigProfile;
import com.purplerupter.bacchanalianmobs.Tags;

import java.io.*;
import java.nio.file.Path;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.*;

public class DefaultConfigCreator {
    private static final String RESOURCES_PATH = "assets/" + Tags.MOD_ID + "/default_configs/";
    private static final long MAX_SIZE = (long) 1024 * 1024 * 1024; // 1 GiB

    public static void createDefaultConfig(final String configFileName, final File configPath) {
        final String defaultConfigSource;

        final String selectedConfigProfile = ConfigProfile.getSelectedProfile();
        switch (selectedConfigProfile) {
            case ConfigProfile.CONFIG_PROFILE_DEFAULT:
                defaultConfigSource = DEFAULT_CONFIG_PREFIX;
                break;

            case ConfigProfile.CONFIG_PROFILE_BLANK:
                defaultConfigSource = BLANK_CONFIG_PREFIX;
                break;

            default:
                // A custom profile, created by user
                return;
        }

        final Path base = configDir.toPath().toAbsolutePath().normalize();
        final Path target = configPath.toPath().toAbsolutePath().normalize();
        if (!target.startsWith(base)) {
            throw new SecurityException("Attempt to write outside config directory: " + target);
        }

//        try (InputStream inputStream = DefaultConfigCreator.class.getClassLoader().getResourceAsStream(RESOURCES_PATH + DEFAULT_CONFIG_PREFIX + configFileName)) {
        try (InputStream inputStream = DefaultConfigCreator.class.getClassLoader().getResourceAsStream(
                RESOURCES_PATH + defaultConfigSource + configFileName
        )) {
            if (inputStream != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder defaultConfig = new StringBuilder();
                String line;

//                while ((line = reader.readLine()) != null) {
//                    defaultConfig.append(line).append("\n");
//                }
                long sizeCounter = 0;
                while ((line = reader.readLine()) != null) {
                    sizeCounter += line.length() + 1; // +1 на \n
                    if (sizeCounter > MAX_SIZE) {
                        throw new IOException("Default config file exceeds size limit of 1 GiB");
                    }
                    defaultConfig.append(line).append("\n");
                }

                try (FileWriter writer = new FileWriter(configPath)) {
                    writer.write(defaultConfig.toString());
//                    if (debug) { System.out.println("Default config was created: " + configPath); }
                    System.out.println("Default config was created: " + configPath);
                }
            } else {
//                if (debug) { System.out.println("Cannot find " + configFileName + " in the 'resources' folder."); }
//                if (debug) { System.out.println(RESOURCES_PATH); }
                System.out.println("Cannot find " + configFileName + " in the 'resources' folder.");
                System.out.println(RESOURCES_PATH);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}