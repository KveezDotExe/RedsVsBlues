package com.kveez.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

public class CameraController extends InputAdapter {

    private final OrthographicCamera camera;
    private final Viewport viewport;

    private final float minZoom = 0.1f; // Приближение
    private final float maxZoom = 2.0f; // Отдаление
    private final float panSpeed = 800f; // Скорость панорамирования
    private final float edgePanThreshold = 10f; // Пиксели от края для скролла мышью


    public CameraController(OrthographicCamera camera, Viewport viewport, float worldWidth, float worldHeight) {
        this.camera = camera;
        this.viewport = viewport;
        camera.zoom = 1f;
        camera.position.set(worldWidth/2f, worldHeight/2f,0);
        camera.update();
    }

    public void update(float delta){

        float moveX = 0f;
        float moveY = 0f;

        //wasd camera control
        if (Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.input.getY();
        int screenWidth = com.badlogic.gdx.Gdx.graphics.getWidth();
        int screenHeight = com.badlogic.gdx.Gdx.graphics.getHeight();

        //edge moving
        if (mouseX < edgePanThreshold) moveX -= 1;
        if (mouseX > screenWidth - edgePanThreshold) moveX += 1;
        if (mouseY < edgePanThreshold) moveY += 1; // Y инвертирован в LibGDX
        if (mouseY > screenHeight - edgePanThreshold) moveY -= 1;

        //normalizing vector
        if (moveX != 0 || moveY != 0){

            float length = (float) Math.sqrt(moveX*moveX + moveY*moveY);
            moveX /= length;
            moveY /= length;

            camera.position.x += moveX * panSpeed * delta * camera.zoom;
            camera.position.y += moveY * panSpeed * delta * camera.zoom;

            camera.update();

        }

    }
    @Override
    public boolean scrolled(float amountX, float amountY){
        camera.zoom += amountY * 0.1f;
        camera.zoom = MathUtils.clamp(camera.zoom, minZoom, maxZoom);
        camera.update();
        return true;
    }
}
