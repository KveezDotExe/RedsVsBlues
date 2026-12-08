package com.kveez.game.components;

public enum Direction {
    LEFT, RIGHT, UP, DOWN;

    public static Direction directionFromVelocity(float vx, float vy, Direction fallback){
        if (vx * vx + vy * vy < 0.01f) return fallback;

        if (Math.abs(vx) >= Math.abs(vy)){
            return vx > 0 ? RIGHT : LEFT;
        }
        return vy > 0 ? UP : DOWN;
    }
}
