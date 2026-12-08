package com.kveez.game.components;

import com.artemis.Component;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ObjectMap;


public class AnimationComponent extends Component {
    public final ObjectMap<String, Animation<TextureRegion>> animations = new ObjectMap<>();
    public String currentKey = "idle_down";
    public float stateTime = 0f;
    public TextureRegion currentFrame;
}
