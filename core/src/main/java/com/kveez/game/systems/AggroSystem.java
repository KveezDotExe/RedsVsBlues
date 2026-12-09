package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.QueryCallback;
import com.badlogic.gdx.physics.box2d.World;
import com.kveez.game.components.AggroComponent;
import com.kveez.game.components.AttackTargetComponent;
import com.kveez.game.components.OwnerComponent;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.faction.FactionService;

public class AggroSystem extends IteratingSystem {

    private ComponentMapper<AggroComponent> mAgro;
    private ComponentMapper<AttackTargetComponent> mTarget;
    private ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<OwnerComponent> mOwner;

    private final World physicsWorld;
    private final FactionService factions;

    private int currentAggressorId;
    private int bestTargetId;
    private float bestDistSq;

    private final QueryCallback aggroCallback;

    public AggroSystem(World physicsWorld, FactionService factions) {
        super(Aspect.all(AggroComponent.class, PhysicsBodyComponent.class));
        this.physicsWorld = physicsWorld;
        this.factions = factions;

        this.aggroCallback = (Fixture fixture) -> {

            Object ud = fixture.getBody().getUserData();
            if (!(ud instanceof Integer)) return true;
            int id = (Integer) ud;

            if(id==currentAggressorId)return true;
            if (!factions.isHostileOrNeutral(currentAggressorId, id)) return true;
            Body body = mBody.get(currentAggressorId).body;

            float dx = fixture.getBody().getPosition().x - body.getPosition().x;
            float dy = fixture.getBody().getPosition().y - body.getPosition().y;
            float dSq = dx*dx+dy*dy;

            if (dSq < bestDistSq){
                bestDistSq = dSq;
                bestTargetId = id;
            }
            return true;
        };
    }


    @Override
    protected void process(int entityId) {
        if (mTarget.has(entityId)) return;

        Body body = mBody.get(entityId).body;
        float cx = body.getPosition().x;
        float cy = body.getPosition().y;
        float r = mAgro.get(entityId).aggroRadiusMeters;

        currentAggressorId = entityId;

        bestTargetId = -1;

        bestDistSq = Float.MAX_VALUE;

        physicsWorld.QueryAABB(aggroCallback, cx - r, cy - r, cx + r, cy + r);

        if (bestTargetId >= 0){
            AttackTargetComponent t = mTarget.create(entityId);
            t.targetEntityId = bestTargetId;
        }
    }
}
