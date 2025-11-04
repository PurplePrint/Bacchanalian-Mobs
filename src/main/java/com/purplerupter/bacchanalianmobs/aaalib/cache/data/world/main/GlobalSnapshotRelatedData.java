package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main;

import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumUpdateFrequencyMode;

public class GlobalSnapshotRelatedData extends SnapshotRelatedDataBase {
    // Частота обновления, применимая к чанкам мира по умолчанию
    public EnumUpdateFrequencyMode defaultUpdateFrequency = EnumUpdateFrequencyMode.defaultModeForWorldSnapshot();
}