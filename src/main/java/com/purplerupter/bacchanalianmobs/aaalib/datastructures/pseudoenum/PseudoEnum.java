//package com.purplerupter.bacchanalianmobs.aaalib.datastructures.pseudoenum;
//
//import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public final class PseudoEnum {
//    private int nextId = 0;
//    private final Int2ObjectOpenHashMap<String> idToName = new Int2ObjectOpenHashMap<>();
//    private final Map<String, Integer> nameToId = new HashMap<>();
//    private boolean locked = false;
//
//    // Добавление значения (только до "закрытия")
//    public int addValue(final String name) {
//        if (locked)
//            throw new IllegalStateException("PseudoEnum is locked");
//
//        if (nameToId.containsKey(name))
//            return nameToId.get(name);
//
//        int id = nextId++;
//        idToName.put(id, name);
//        nameToId.put(name, id);
//        return id;
//    }
//
//    // "Закрытие" - больше не добавляем, как у enum фиксированный набор
//    public void lock() {
//        locked = true;
//    }
//
//    // Получить ID по имени
//    public int getId(final String name) {
//        Integer id = nameToId.get(name);
//        if (id == null)
//            throw new IllegalArgumentException("Unknown name: " + name);
//        return id;
//    }
//
//    // Получить имя по ID
//    public String getName(final int id) {
//        String name = idToName.get(id);
//        if (name == null)
//            throw new IllegalArgumentException("Unknown id: " + id);
//        return name;
//    }
//
//    // Количество значений
//    public int size() {
//        return idToName.size();
//    }
//
//
//    public static PseudoEnum initNewEnum(final String... values) {
//        final PseudoEnum pseudoEnum = new PseudoEnum();
//        for (final String value : values) {
//            pseudoEnum.addValue(value);
//        }
//        pseudoEnum.lock();
//        return pseudoEnum;
//    }
//}