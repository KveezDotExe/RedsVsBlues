package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.components.*;

public class AnimationSystem extends IteratingSystem {
    private ComponentMapper<AnimationComponent> mAnim;
    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<DirectionComponent> mDir;
    private ComponentMapper<AttackComponent> mAttack;
    private ComponentMapper<AttackTargetComponent> mTarget;
    private ComponentMapper<PhysicsBodyComponent> mBody;
    private static final float MIN_SPEED_SQ = 0.01f;

    public AnimationSystem() {
        super(Aspect.all(AnimationComponent.class, VelocityComponent.class, DirectionComponent.class));
    }
    @Override
    protected void process(int entityId) {
        AnimationComponent anim = mAnim.get(entityId);
        VelocityComponent vel = mVel.get(entityId);
        DirectionComponent dir = mDir.get(entityId);
        AttackComponent atk = mAttack.get(entityId);
        AttackTargetComponent target = mTarget.get(entityId);
        Body body = mBody.get(entityId).body;

        float dx;
        float dy;
        float distSq = 10000f;
        float rangeSq = 0f;
        float speedSq;

        if (target != null) {
            Body targetBody = mBody.get(target.targetEntityId).body;
            dx = targetBody.getPosition().x - body.getPosition().x;
            dy = targetBody.getPosition().y - body.getPosition().y;
            distSq = dx*dx+dy*dy;
            rangeSq = atk.attackRangeMeters * atk.attackRangeMeters;

        }



        speedSq = vel.vx * vel.vx + vel.vy * vel.vy;
        String state = (speedSq > MIN_SPEED_SQ) ? "run" : "idle";

        String key = state + "_" + dir.current.name().toLowerCase();

        if (vel.vx == 0 && vel.vy == 0 && atk.coolDownRemaining <= 0.2f && distSq <= rangeSq) {
            key = "attack_" + dir.current.name().toLowerCase();

        }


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
