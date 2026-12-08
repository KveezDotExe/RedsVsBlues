package com.kveez.game.faction;

import com.artemis.ComponentMapper;
import com.artemis.World;
import com.kveez.game.Relation;
import com.kveez.game.components.OwnerComponent;

public class FactionService {
    private final PlayerRegistry registry;
    private final ComponentMapper<OwnerComponent> mOwner;

    public FactionService(PlayerRegistry registry, World ecsWorld){
        this.registry = registry;
        this.mOwner = ecsWorld.getMapper(OwnerComponent.class);
    }

    public int getOwner(int entityId){
        OwnerComponent c = mOwner.get(entityId);
        return c != null ? c.playerId : -1;
    }

    public Relation getRelation(int entityA, int entityB){
        int pA = getOwner(entityA);
        int pB = getOwner(entityB);

        if (pA < 0 || pB < 0) return Relation.NEUTRAL;

        return registry.getPlayerRelation(entityA, entityB);

    }

    public boolean isHostile(int entityA, int entityB){
        return getRelation(entityA,entityB) == Relation.ENEMY;
    }

    public boolean isFriendly(int entityA, int entityB){
        Relation r = getRelation(entityA, entityB);
        return r == Relation.SELF || r == Relation.ALLY;
    }

}
