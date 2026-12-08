package com.kveez.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ObjectMap;

public class UnitAnimationLoader {

    private static final Json json = new Json();

    public UnitAnimationLoader(){}

    public static UnitAnimationDescriptor loadDescriptor(String jsonPath){
        return json.fromJson(UnitAnimationDescriptor.class, Gdx.files.internal(jsonPath));
    }

    public static ObjectMap<String, Animation<TextureRegion>> build(Texture texture, UnitAnimationDescriptor desc){
        int cols = texture.getWidth() / desc.frameWidth;
        int rows = texture.getHeight() / desc.frameHeight;

        if (cols == 0 || rows == 0) {
            throw new IllegalArgumentException("frameWidth/Height bigger than texture "
                + texture.getWidth() + "x" + texture.getHeight());
        }

        ObjectMap<String, Animation<TextureRegion>> result = new ObjectMap<>();
        for (UnitAnimationDescriptor.NamedAnimation def : desc.animations){
            if (def.row < 0 || def.row >= rows) {
                throw new IllegalArgumentException("'" + def.name + "': row=" + def.row
                    + " out of range [0.." + rows + ")");
            }
            if (def.start < 0 || def.start + def.count > cols) {
                throw new IllegalArgumentException("'" + def.name + "': frames [" + def.start
                    + ".." + (def.start + def.count) + ") our of range [0.." + cols + ")");
            }

            TextureRegion[] frames = new TextureRegion[def.count];
            for (int i = 0; i < def.count; i++){
                int x = (def.start + i) * desc.frameHeight;
                int y = def.row * desc.frameHeight;
                frames[i] = new TextureRegion(texture, x, y, desc.frameWidth, desc.frameHeight);
            }

            Animation<TextureRegion> animation = new Animation<>(def.duration, frames);
            animation.setPlayMode(def.loop ? Animation.PlayMode.LOOP : Animation.PlayMode.NORMAL);
            result.put(def.name, animation);
        }
        return result;
    }
}
