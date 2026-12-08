package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kveez.game.components.AnimationComponent;
import com.kveez.game.components.DirectionComponent;
import com.kveez.game.components.VelocityComponent;

public class AnimationSystem extends IteratingSystem {
    private ComponentMapper<AnimationComponent> mAnim;
    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<DirectionComponent> mDir;
    private static final float MIN_SPEED_SQ = 0.01f;

    public AnimationSystem() {
        super(Aspect.all(AnimationComponent.class, VelocityComponent.class, DirectionComponent.class));
    }
    @Override
    protected void process(int entityId) {
        AnimationComponent anim = mAnim.get(entityId);
        VelocityComponent vel = mVel.get(entityId);
        DirectionComponent dir = mDir.get(entityId);

        float speedSq = vel.vx * vel.vx + vel.vy * vel.vy;

        String state = (speedSq > MIN_SPEED_SQ) ? "run" : "idle";

        String key = state + "_" + dir.current.name().toLowerCase();

        if (!key.equals(anim.currentKey) && anim.animations.containsKey(key)){
            anim.currentKey = key;
            anim.stateTime = 0f;
        }

        Animation<TextureRegion> animation = anim.animations.get(anim.currentKey);
        if (animation != null){
            anim.stateTime += world.getDelta();
            anim.currentFrame = animation.getKeyFrame(anim.stateTime, true);
        }
    }
}
