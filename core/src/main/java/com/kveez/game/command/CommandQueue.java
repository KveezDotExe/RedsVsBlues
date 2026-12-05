package com.kveez.game.command;

import com.artemis.World;

import java.util.ArrayDeque;

public class CommandQueue {
    private final ArrayDeque<Command> queue = new ArrayDeque<>();

    public void enqueue(Command cmd) {
        queue.add(cmd);
    }


    public void process(World ecs) {
        Command cmd;
        while ((cmd = queue.poll()) != null) {
            cmd.execute(ecs);
        }
    }

    public int size() { return queue.size(); }
}
