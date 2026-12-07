package com.kveez.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public Assets assets;

    @Override
    public void create() {
        assets = new Assets();
        assets.loadMapAssets();
        setScreen(new GameScreen(this));
    }

    @Override
    public void dispose(){
        super.dispose();
        if (assets != null){
            assets.dispose();
        }
    }
}
