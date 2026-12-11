package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;

import com.kveez.game.components.HealthComponent;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.ProjectileComponent;
import com.kveez.game.components.RotationComponent;

public class ProjectileSystem extends IteratingSystem {

    private ComponentMapper<ProjectileComponent> mProj;
    private ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<HealthComponent> mHp;
    private ComponentMapper<RotationComponent> mRot;

    public ProjectileSystem(){
        super(Aspect.all(ProjectileComponent.class, PhysicsBodyComponent.class, HealthComponent.class));
    }


    @Override
    protected void process(int entityId) {

        ProjectileComponent p = mProj.get(entityId);
        HealthComponent hp = mHp.get(entityId);

        if (hp.isDead){
            return;
        }

        p.leftTimeRemaining -= world.getDelta();

        if (p.leftTimeRemaining <= 0){
            hp.current = 0;
            return;
        }

        Body body = mBody.get(entityId).body;
        if (p.targetEntityId >= 0 && world.getEntityManager().isActive(p.targetEntityId)){
            Body targetBody = mBody.get(p.targetEntityId).body != null ? mBody.get(p.targetEntityId).body : null;
            if (targetBody != null){

                float dx = targetBody.getPosition().x - body.getPosition().x;
                float dy = targetBody.getPosition().y - body.getPosition().y;
                float len = (float) Math.sqrt(dx * dx + dy * dy);

                if (len > 0.001f){
                    float v = p.speedMps;
                    body.setLinearVelocity((dx / len) * v, (dy / len) * v);

                }
            }

        }

        RotationComponent rot = mRot.get(entityId);
        if (rot != null){
            float vx = body.getLinearVelocity().x;
            float vy = body.getLinearVelocity().y;
            if (vx * vx + vy * vy > 0.0001f){
                rot.angle = (float) Math.atan2(vy, vx);

            }
        }

    }
}
