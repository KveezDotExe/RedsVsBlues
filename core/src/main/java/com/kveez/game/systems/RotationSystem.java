package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.kveez.game.components.RotationComponent;
import com.kveez.game.components.VelocityComponent;

public class RotationSystem extends IteratingSystem {

    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<RotationComponent> mRot;

    private static final float MIN_SPEED_SQ = 0.01f;

    public RotationSystem(){
        super(Aspect.all(VelocityComponent.class, RotationComponent.class));
    }

    @Override
    protected void process(int entityId) {
        VelocityComponent vel = mVel.get(entityId);
        RotationComponent rot = mRot.get(entityId);
        float speedSq = vel.vx * vel.vx + vel.vy * vel.vy;
        if (speedSq > MIN_SPEED_SQ){
            rot.angle = (float)Math.atan2(vel.vy, vel.vx);
        }
    }
}
