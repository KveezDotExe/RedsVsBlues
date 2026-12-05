package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.GameConfig;
import com.kveez.game.components.MoveToComponent;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.VelocityComponent;

public class MoveToSystem extends IteratingSystem {

    private ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<MoveToComponent> mMoveTo;

    private static final float SPEED_MPS = 3f; //later transfer it in unit stats

    public MoveToSystem() {
        super(Aspect.all(MoveToComponent.class, PhysicsBodyComponent.class, VelocityComponent.class));
    }

    @Override
    protected void process(int entityId) {
        Body body = mBody.get(entityId).body;
        MoveToComponent mt = mMoveTo.get(entityId);
        VelocityComponent vel = mVel.get(entityId);

        float dx = mt.targetX - body.getPosition().x;
        float dy = mt.targetY - body.getPosition().y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        float stopMeters = mt.stopDistancePixels / GameConfig.PIXEL_PER_METER;

        if (dist <= stopMeters) {
            vel.vx = 0;
            vel.vy = 0;
            mMoveTo.remove(entityId);
            return;
        }

        vel.vx = (dx / dist) * SPEED_MPS * GameConfig.PIXEL_PER_METER;
        vel.vy = (dy / dist) * SPEED_MPS * GameConfig.PIXEL_PER_METER;
    }

}
