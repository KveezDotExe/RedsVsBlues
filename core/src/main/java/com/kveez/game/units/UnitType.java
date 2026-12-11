package com.kveez.game.units;

import com.kveez.game.components.AttackComponent.AttackType;

public enum UnitType {
    SOLDIER("Characters/Soldiers/Melee/SwordsmanTemplate.png", "Characters/Soldiers/Melee/swordman.json", AttackType.MELEE),
    WORKER("Characters/Workers/FarmerTemplate.png", "Characters/Workers/worker.json", AttackType.MELEE),
    BOWMAN("Characters/Soldiers/Ranged/BowmanTemplate.png", "Characters/Soldiers/Ranged/bowman.json", AttackType.RANGED);

    public final String texturePath;
    public final String jsonPath;
    public final AttackType attackType;

    UnitType(String texturePath, String jsonPath, AttackType attackType) {
        this.texturePath = texturePath;
        this.jsonPath = jsonPath;
        this.attackType = attackType;
    }
}
