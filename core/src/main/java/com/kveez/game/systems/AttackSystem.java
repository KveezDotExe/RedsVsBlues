package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.GameConfig;
import com.kveez.game.ProjectileFactory;
import com.kveez.game.components.*;
import com.kveez.game.faction.FactionService;
import com.kveez.game.units.ProjectileType;

public class AttackSystem extends IteratingSystem {

    private ComponentMapper<AttackComponent> mAttack;
    private ComponentMapper<AttackTargetComponent> mTarget;
    private ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<HealthComponent> mHealth;
    private ComponentMapper<RotationComponent> mRot;
    private ComponentMapper<DirectionComponent> mDir;

    private final FactionService factionService;
    private final ProjectileFactory projectileFactory;

    public AttackSystem(FactionService factionService, ProjectileFactory projectileFactory) {
        super(Aspect.all(AttackTargetComponent.class, HealthComponent.class, PhysicsBodyComponent.class, VelocityComponent.class));
        this.factionService = factionService;
        this.projectileFactory = projectileFactory;
    }

    public void processWinUp(int entityId, AttackComponent atk){

        if (!world.getEntityManager().isActive(atk.pendingFireId)){
            cancelWinUp(atk);
            return;
        }
        HealthComponent targetHp = mHealth.get(atk.pendingFireId);
        if (targetHp == null || targetHp.isDead){
            cancelWinUp(atk);
            return;
        }

        VelocityComponent vel = mVel.get(entityId);
        vel.vx = 0f;
        vel.vy = 0f;

        atk.windUpRemaining -= world.getDelta();

        if (atk.windUpRemaining <= 0){
            fire(entityId, atk, targetHp);
            atk.pendingFire = false;
            atk.windUpRemaining = atk.windUpSeconds;
            atk.pendingFireId = -1;
        }


    }
    public void cancelWinUp(AttackComponent atk){
        atk.pendingFire = false;
        atk.windUpRemaining = 0f;
        atk.pendingFireId = -1;
    }
    public void fire(int entityId, AttackComponent atk, HealthComponent targetHp){
        Body body = mBody.get(entityId).body;
        Body targetBody = mBody.get(atk.pendingFireId).body;
        if (atk.attackType != AttackComponent.AttackType.RANGED){
            targetHp.current -= atk.damage;
        }else {
            int owner = factionService.getOwner(entityId);
            projectileFactory.spawn(ProjectileType.ARROW,body.getPosition().x * GameConfig.PIXEL_PER_METER, body.getPosition().y * GameConfig.PIXEL_PER_METER, atk.pendingFireId, targetBody.getPosition().x * GameConfig.PIXEL_PER_METER, targetBody.getPosition().y * GameConfig.PIXEL_PER_METER, atk.damage, owner, atk.projectileSpeedMps);
        }
    }


    @Override
    protected void process(int entityId) {
        AttackTargetComponent target = mTarget.get(entityId);
        AttackComponent atck = mAttack.get(entityId);
        Body body = mBody.get(entityId).body;
        VelocityComponent vel = mVel.get(entityId);

        if (!world.getEntityManager().isActive(entityId)) return;
        if (target == null) return;

        PhysicsBodyComponent bodyComp = mBody.get(entityId);
        if (atck == null || bodyComp == null || vel == null) return;

        if (atck.pendingFire){
            processWinUp(entityId, atck);
            return;
        }

        int targetId = target.targetEntityId;

        HealthComponent targetHP = mHealth.get(targetId);

        if (!world.getEntityManager().isActive(targetId)){
            world.edit(entityId).remove(AttackTargetComponent.class);
            return;
        }
        if (targetHP.isDead || targetHP == null){
            world.edit(targetId).remove(AttackTargetComponent.class);
            return;
        }
        try {
            if(!factionService.isHostileOrNeutral(entityId, targetId)){
                world.edit(targetId).remove(AttackTargetComponent.class);
            }
        }catch (IllegalArgumentException e){
            Gdx.app.error("AttackSystem", "entityId=" + entityId
                + " targetId=" + targetId + " ownerSelf=" + factionService.getOwner(entityId)
                + " ownerTarget=" + factionService.getOwner(targetId), e);
            throw e;
        }


        Body targetBody = mBody.get(targetId).body;
        float dx = targetBody.getPosition().x - body.getPosition().x;
        float dy = targetBody.getPosition().y - body.getPosition().y;
        float distSq = dx*dx+dy*dy;
        float rangeSq = atck.attackRangeMeters * atck.attackRangeMeters;

        if (distSq > rangeSq){

            float dist = (float)Math.sqrt(distSq);
            float speed = GameConfig.UNIT_MOVE_SPEED_MPS;
            vel.vx = (dx/dist) * speed * GameConfig.PIXEL_PER_METER;
            vel.vy = (dy/dist) * speed * GameConfig.PIXEL_PER_METER;
        }else {
            vel.vx = 0;
            vel.vy = 0;

            float angle = (float)Math.atan2(dx,dy);
            RotationComponent rotation = mRot.get(entityId);
            DirectionComponent dir = mDir.get(entityId);
            if (rotation != null){
                rotation.angle = angle;
            }
            if (dir != null){
                dir.current = Direction.directionFromVelocity(dx,dy,dir.current);
            }

            atck.coolDownRemaining -= world.getDelta();

            if (atck.coolDownRemaining <= 0){
                atck.pendingFire = true;
                atck.pendingFireId = targetId;
                atck.windUpRemaining = atck.windUpSeconds;
                atck.triggered = true;
                atck.coolDownRemaining = atck.coolDownSeconds;
            }


        }

    }
}
