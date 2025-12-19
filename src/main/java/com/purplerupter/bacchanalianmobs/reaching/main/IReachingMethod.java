package com.purplerupter.bacchanalianmobs.reaching.main;

public interface IReachingMethod {
    EnumReachTargetAI getVariant();


    void stopAdvancedReaching();

    /*
    Аналогичный метод для начала отсутствует. Такова архитектура:
    доступные методы выбираются в ReachTaskSelectionLogic, там же вызывается активация нужного способа.
     */
}