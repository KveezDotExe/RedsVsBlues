package com.kveez.game;

public enum UnitType {
    SOLDIER("Characters/Soldiers/Melee/SwordsmanTemplate.png", "Characters/Soldiers/Melee/swordman.json"),
    WORKER("Characters/Workers/FarmerTemplate.png", "Characters/Workers/worker.json"),
    BOWMAN("Characters/Soldiers/Ranged/BowmanTemplate.png", "Characters/Soldiers/Ranged/bowman.json");

    public final String texturePath;
    public final String jsonPath;

    UnitType(String texturePath, String jsonPath) {
        this.texturePath = texturePath;
        this.jsonPath = jsonPath;
    }
}
