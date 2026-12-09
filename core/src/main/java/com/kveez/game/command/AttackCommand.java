package com.kveez.game.command;

import com.artemis.ComponentMapper;
import com.artemis.World;
import com.kveez.game.components.AttackTargetComponent;
import com.kveez.game.components.HealthComponent;
import com.kveez.game.components.MoveToComponent;

public class AttackCommand implements Command{

    private final int[] entityIds;
    private final int targetEntityId;

    public AttackCommand(int[] entityIds, int targetEntityId) {
        this.entityIds = entityIds;
        this.targetEntityId = targetEntityId;
    }

    @Override
    public void execute(World ecs) {
        if (!ecs.getEntityManager().isActive(targetEntityId)) return;
        ComponentMapper<HealthComponent> mHealth = ecs.getMapper(HealthComponent.class);
        if (!mHealth.has(targetEntityId)) return;
        ComponentMapper<AttackTargetComponent> mTarget = ecs.getMapper(AttackTargetComponent.class);
        ComponentMapper<MoveToComponent> mMoveTo = ecs.getMapper(MoveToComponent.class);

        for (int id : entityIds) {
            if (!ecs.getEntityManager().isActive(id)) continue;
            if (mMoveTo.has(id)) ecs.edit(id).remove(MoveToComponent.class);
            AttackTargetComponent t = mTarget.get(id);
            if (t == null) t = mTarget.create(id);
            t.targetEntityId = targetEntityId;
        }
    }
}
