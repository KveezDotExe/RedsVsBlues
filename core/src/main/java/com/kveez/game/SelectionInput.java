package com.kveez.game;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.kveez.game.command.AttackCommand;
import com.kveez.game.command.CommandQueue;
import com.kveez.game.command.MoveCommand;
import com.kveez.game.faction.FactionService;

public class SelectionInput extends InputAdapter {
    private static final int CLICK_THRESHOLD_PX = 5;

    private final SelectionManager selectionManager;
    private final Viewport viewport;
    private final OrthographicCamera camera;
    private final CommandQueue commandQueue;

    private boolean dragging;
    private int dragStartX, dragStartY;
    private int dragCurrentX, dragCurrentY;

    private final Vector3 tmpA = new Vector3();
    private final Vector3 tmpB = new Vector3();

    private final FactionService faction;

    public SelectionInput(SelectionManager sm, Viewport viewport,
                          OrthographicCamera camera, CommandQueue cq, FactionService faction) {
        this.selectionManager = sm;
        this.viewport = viewport;
        this.camera = camera;
        this.commandQueue = cq;
        this.faction = faction;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            dragging = true;
            dragStartX = dragCurrentX = screenX;
            dragStartY = dragCurrentY = screenY;
            return true;
        }
        if (button == Input.Buttons.RIGHT) {
            issueRightClickCommand(screenX, screenY);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (dragging) {
            dragCurrentX = screenX;
            dragCurrentY = screenY;
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT || !dragging) return false;
        dragging = false;

        int dx = Math.abs(screenX - dragStartX);
        int dy = Math.abs(screenY - dragStartY);

        if (dx < CLICK_THRESHOLD_PX && dy < CLICK_THRESHOLD_PX) {

            screenToWorld(tmpA, screenX, screenY);
            selectionManager.selectAt(
                tmpA.x / GameConfig.PIXEL_PER_METER,
                tmpA.y / GameConfig.PIXEL_PER_METER);
        } else {

            screenToWorld(tmpA, dragStartX, dragStartY);
            screenToWorld(tmpB, screenX, screenY);


            float minX = Math.min(tmpA.x, tmpB.x) / GameConfig.PIXEL_PER_METER;
            float minY = Math.min(tmpA.y, tmpB.y) / GameConfig.PIXEL_PER_METER;
            float maxX = Math.max(tmpA.x, tmpB.x) / GameConfig.PIXEL_PER_METER;
            float maxY = Math.max(tmpA.y, tmpB.y) / GameConfig.PIXEL_PER_METER;

            selectionManager.selectInAabb(minX, minY, maxX, maxY);
        }
        return true;
    }

    private Vector3 screenToWorld(Vector3 out, int sx, int sy) {
        out.set(sx, sy, 0);
        camera.unproject(out,
            viewport.getScreenX(), viewport.getScreenY(),
            viewport.getScreenWidth(), viewport.getScreenHeight());
        return out;
    }

    private void issueRightClickCommand(int sx, int sy) {
        if (selectionManager.getSelectedCount() == 0) return;
        screenToWorld(tmpA, sx, sy);
        float mx = tmpA.x/GameConfig.PIXEL_PER_METER;
        float my = tmpA.y/GameConfig.PIXEL_PER_METER;
        int[] ids = selectionManager.getSelected().toArray();

        int targetId = selectionManager.pickAnyEntityAt(mx,my);

        if (targetId >= 0 && faction.isHostileOrNeutral(ids[0], targetId)){
            commandQueue.enqueue(new AttackCommand(ids, targetId));
            return;
        }

        commandQueue.enqueue(new MoveCommand(ids, tmpA.x / GameConfig.PIXEL_PER_METER, tmpA.y / GameConfig.PIXEL_PER_METER));
    }

    public boolean isDragging() {
        if (!dragging) return false;
        return Math.abs(dragCurrentX - dragStartX) > CLICK_THRESHOLD_PX
            || Math.abs(dragCurrentY - dragStartY) > CLICK_THRESHOLD_PX;
    }
    public int getDragStartX() { return dragStartX; }
    public int getDragStartY() { return dragStartY; }
    public int getDragCurrentX() { return dragCurrentX; }
    public int getDragCurrentY() { return dragCurrentY; }
}
