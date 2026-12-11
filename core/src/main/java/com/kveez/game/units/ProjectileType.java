package com.kveez.game.units;

public enum ProjectileType {

    ARROW("Objects/ArrowShort.png", "Objects/ArrowShort.json");

    public final String texturePath, jsonPath;

    ProjectileType(String texturePath, String jsonPath){
        this.texturePath = texturePath;
        this.jsonPath = jsonPath;
    }

}
