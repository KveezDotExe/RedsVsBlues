package com.kveez.game.command;

import com.artemis.ComponentMapper;
import com.artemis.World;
import com.kveez.game.components.AttackTargetComponent;
import com.kveez.game.components.MoveToComponent;

public class MoveCommand implements Command {
    private final int[] entityIds;
    private final float targetX, targetY; // в метрах

    public MoveCommand(int[] entityIds, float targetX, float targetY) {
        this.entityIds = entityIds;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    @Override
    public void execute(World ecs) {
        ComponentMapper<MoveToComponent> mMoveTo = ecs.getMapper(MoveToComponent.class);
        ComponentMapper<AttackTargetComponent> mTarget = ecs.getMapper(AttackTargetComponent.class);

        int n = entityIds.length;
        if (n == 0) return;
        //create a grid
        int cols = (int) Math.ceil(Math.sqrt(n));
        int rows = (n + cols - 1) / cols;
        float spacing = 2f; //meters between units
        for (int i = 0; i < n; i++) {
            int id = entityIds[i];
            if (mTarget.has(id)){
                ecs.edit(id).remove(AttackTargetComponent.class);
            }
            if (!ecs.getEntityManager().isActive(id)) continue;

            int row = i / cols;
            int col = i % cols;

            float offX = (col - (cols - 1) / 2f) * spacing;
            float offY = (row - (rows - 1) / 2f) * spacing;

            MoveToComponent mt = mMoveTo.get(id);
            if (mt == null) mt = mMoveTo.create(id);
            mt.targetX = targetX + offX;
            mt.targetY = targetY + offY;
        }
    }
}
