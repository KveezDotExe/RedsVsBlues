package com.kveez.game.command;

import com.artemis.World;

public interface Command {
    public void execute(World ecs);
}
