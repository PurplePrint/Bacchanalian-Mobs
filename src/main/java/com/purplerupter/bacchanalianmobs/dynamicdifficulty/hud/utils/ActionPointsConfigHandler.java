//package com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.utils;
//
//import net.minecraftforge.fml.relauncher.Side;
//import net.minecraftforge.fml.relauncher.SideOnly;
//
//import java.io.*;
//import java.util.ArrayList;
//import java.util.List;
//
//@SideOnly(Side.CLIENT)
//public class ActionPointsConfigHandler {
//    public static final String fileName = "action_points_storage.txt";
//    public static File configPath;
//
//    public ActionPointsConfigHandler(File configDir) {
//        configPath = new File(configDir + fileName);
//        loadConfig();
//    }
//
//    private void loadConfig() {
//        if (!configPath.exists()) {
//            createDefaultConfig();
//        }
//    }
//
//    private void createDefaultConfig() {
//        try {
//            configPath.getParentFile().mkdirs();
//            configPath.createNewFile();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static void saveActionPointsEntry(ActionPointsStorage storage) {
//        if (!configPath.exists()) {
//            return;
//        }
//
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(configPath, true))) {
//            // Записываем одну строку с записью toString() объекта
//            writer.write(storage.toString());
//            writer.newLine();  // Переход на новую строку
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static List<ActionPointsStorage> getAllActionPointsFromDisk() {
//        List<ActionPointsStorage> listAll = new ArrayList<>();
//
//        if (!configPath.exists()) {
//            return listAll;
//        }
//
//        try (BufferedReader reader = new BufferedReader(new FileReader(configPath))) {
//            String line;
//            while ((line = reader.readLine()) != null) {
//                String[] parts = line.split(":");  // Ожидаем формат "amount:timestamp"
//                if (parts.length == 2) {
//                    try {
//                        double amount = Double.parseDouble(parts[0]);
//                        long timeStamp = Long.parseLong(parts[1]);
//                        ActionPointsStorage storage = new ActionPointsStorage(amount, timeStamp);
//                        listAll.add(storage);
//
//                    } catch (NumberFormatException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//        return listAll;
//    }
//
//    public static void clearActionPointsStorage() {
//        if (!configPath.exists()) {
//            return;
//        }
//
//        // Используем FileWriter в режиме перезаписи для очистки содержимого файла
//        try (FileWriter writer = new FileWriter(configPath, false)) {  // false - перезаписываем файл, а не добавляем к существующему содержимому
//            // Просто не пишем ничего, файл будет очищен
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//}