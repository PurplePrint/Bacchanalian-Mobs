package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumDataLifespanMode;

public interface IDataContainer<T> {
    T getData();
    T getData(final EnumDataLifespanMode dataLifespanMode);
}