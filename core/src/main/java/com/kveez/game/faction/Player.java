package com.kveez.game.faction;

public class Player {
    public final int id;
    public final int teamId;
    public final String name;
    public final boolean isHuman;

    public Player(int id, int teamId, String name, boolean isHuman) {
        this.id = id;
        this.teamId = teamId;
        this.name = name;
        this.isHuman = isHuman;
    }
}
