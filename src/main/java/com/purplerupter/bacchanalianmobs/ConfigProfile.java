package com.purplerupter.bacchanalianmobs;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class ConfigProfile {
    public static final String SELECTOR_FILE_NAME = "selected_profile.txt";
    public static final String CONFIG_PROFILE_DEFAULT = "default";
    public static final String CONFIG_PROFILE_BLANK = "blank";

    private static String selectedProfile = getDefaultConfigProfile();

    public static void createProfileDefault(final File configRoot) {
        final File profileDefaultFolder = new File(configRoot, CONFIG_PROFILE_DEFAULT);
        if (!profileDefaultFolder.exists()) {
            profileDefaultFolder.mkdirs();
        }
    }

    public static void createProfileBlank(final File configRoot) {
        final File profileBlankFolder = new File(configRoot, CONFIG_PROFILE_BLANK);
        if (!profileBlankFolder.exists()) {
            profileBlankFolder.mkdirs();
        }
    }

    public static File getConfigProfile(final File configRoot) {
        File configDir;

        try {
            if (!configRoot.exists() && !configRoot.mkdirs()) {
                throw new IOException("Failed to create root folder: " + configRoot);
            }

            final File configFile = new File(configRoot, SELECTOR_FILE_NAME);

            // если файла нет — создаём с дефолтным именем
            if (!configFile.exists()) {
                Files.write(configFile.toPath(),
                        (getDefaultConfigProfile() + System.lineSeparator()).getBytes("UTF-8"),
                        StandardOpenOption.CREATE_NEW);
            }

            // читаем строку
            final List<String> lines = Files.readAllLines(configFile.toPath());
            String dirName = (lines.isEmpty() ? "" : lines.get(0).trim());
            if (dirName.isEmpty()) {
                dirName = getDefaultConfigProfile();
            }

            configDir = new File(configRoot, dirName);

            if (!configDir.exists() || !configDir.isDirectory()) {
                throw new IOException("Subfolder " + dirName + " is missing from " + configRoot.getAbsolutePath()
                        + ". Please make sure you have specified the correct Profile name and that the folder exists.");
            }

            // итоговый configDir
            selectedProfile = dirName;

        } catch (IOException e) {
            // на случай жёсткого сбоя: откат к дефолту
            e.printStackTrace();
            configDir = new File(configRoot, getDefaultConfigProfile());
            configDir.mkdirs();
        }

        return configDir;
    }

    private static String getDefaultConfigProfile() {
        return CONFIG_PROFILE_DEFAULT;
    }

    public static String getSelectedProfile() {
        return selectedProfile;
    }
}