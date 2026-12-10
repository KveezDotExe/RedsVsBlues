package com.kveez.game.physics;

import com.artemis.ComponentMapper;
import com.artemis.World;
import com.badlogic.gdx.physics.box2d.*;
import com.kveez.game.GameConfig;
import com.kveez.game.components.ProjectileComponent;

import java.util.ArrayDeque;

public class ProjectileContactListener implements ContactListener {

    public static class HitEvent {
        public final int projectileId;
        public final int hitEntityId;
        public HitEvent(int projectileId, int hitEntityId){
            this.hitEntityId = hitEntityId;
            this.projectileId = projectileId;
        }
    }

    private final ArrayDeque<HitEvent> queue;
    private final ComponentMapper<ProjectileComponent> mProj;

    public ProjectileContactListener(World ecsWorld, ArrayDeque<HitEvent> queue){
        this.queue = queue;
        this.mProj = ecsWorld.getMapper(ProjectileComponent.class);
    }

    private int idProjectile (Fixture f){
        if (f.getFilterData().categoryBits != GameConfig.CAT_PROJECTILE){
            return -1;
        }
        Object ud = f.getBody().getUserData();

        return (ud instanceof Integer) ? (Integer) ud : -1;
    }


    @Override
    public void beginContact(Contact contact) {
        Fixture a = contact.getFixtureA();
        Fixture b = contact.getFixtureB();

        int projId = idProjectile(a);
        Fixture other = b;
        if (projId < 0){
            projId = idProjectile(b);
            other = a;
        }
        if (projId < 0) return;

        Object otherUd = other.getBody().getUserData();
        int hitEntityId = otherUd instanceof Integer ? (Integer) otherUd : -1;
        System.out.println(projId);
        System.out.println(hitEntityId);
        queue.add(new HitEvent(projId, hitEntityId));
    }

    @Override
    public void endContact(Contact contact) {

    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {

    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {

    }
}
