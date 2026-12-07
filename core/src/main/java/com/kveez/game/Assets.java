package com.kveez.game;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

public class Assets {

    public static final String MAP = "map/neverland.tmx";
    public static final String ATLAS_UNITS = "units/units.atlas"; //coming soon...
    public static final String ATLAS_UI = "ui.atlas"; //coming soon...

    private final AssetManager assetManager;

    public Assets(){

        assetManager = new AssetManager(new InternalFileHandleResolver());
        assetManager.setLoader(TiledMap.class, new TmxMapLoader(new InternalFileHandleResolver()));

    }

    public void loadMapAssets(){
        assetManager.load(MAP, TiledMap.class);
        //assetManager.load(ATLAS_UNITS, TextureAtlas.class);
        assetManager.finishLoading();

    }

    public TiledMap getMap()    { return assetManager.get(MAP, TiledMap.class); }
    // ---------DON'T FORGET TO UNCOMMENT----------
    //public TextureAtlas getUnitsAtlas(){ return assetManager.get(ATLAS_UNITS, TextureAtlas.class); }

    public AssetManager getManager()  { return assetManager; }

    public void dispose() {
        assetManager.dispose();
    }


}
