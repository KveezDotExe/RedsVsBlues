package com.kveez.game;

import com.badlogic.gdx.utils.Array;

public class UnitAnimationDescriptor {
    public int frameWidth, frameHeight;
    public Array<NamedAnimation> animations = new Array<>();
    public static class NamedAnimation{
        public String name;
        public int row;
        public int start = 0;
        public int count;
        public float duration = 0.1f;
        public boolean loop = true;
    }
}
