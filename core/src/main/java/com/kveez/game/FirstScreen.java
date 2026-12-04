package com.kveez.game;

import com.artemis.World;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private final Main game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer sr;

    //ECS
    private World ecsWorld;

    //physics
    private com.badlogic.gdx.physics.box2d.World physicsWorld;
    private Box2DDebugRenderer box2dDebug;

    //camera
    private CameraController cameraController;

    public FirstScreen (Main game){
        this.game = game;
        Box2D.init();
    }
    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(GameConfig.VIRTUAL_WIDTH,GameConfig.VIRTUAL_HEIGHT, camera);
        sr = new ShapeRenderer();
        physicsWorld = new com.badlogic.gdx.physics.box2d.World(new Vector2(0,0), true);
        box2dDebug = new Box2DDebugRenderer();
        //
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
    }
}
