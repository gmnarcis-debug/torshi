package com.example.data.seed

object TorshiSeedCatalog {
    fun getAllSeedPickles(): List<SeedPickle> =
        TraditionalSeedData.getPickles() +
            EggplantSeedData.getPickles() +
            VegetableSeedData.getPickles() +
            FruitSeedData.getPickles() +
            LocalSpecialSeedData.getPickles() +
            InternationalSeedData.getPickles()
}
