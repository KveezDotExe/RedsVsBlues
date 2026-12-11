package com.kveez.game;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.kveez.game.units.ProjectileType;
import com.kveez.game.units.UnitType;

public class Assets {

    public static final String MAP = "map/neverland.tmx";

    public static final String ATLAS_UI = "ui.atlas"; //coming soon...

    private final AssetManager assetManager;

    public Assets(){

        assetManager = new AssetManager(new InternalFileHandleResolver());
        assetManager.setLoader(TiledMap.class, new TmxMapLoader(new InternalFileHandleResolver()));
    }

    public void loadMapAssets(){
        assetManager.load(MAP, TiledMap.class);
        for (UnitType type : UnitType.values()){
            assetManager.load(type.texturePath, Texture.class);
        }
        for (ProjectileType type : ProjectileType.values()){
            assetManager.load(type.texturePath, Texture.class);
        }
        assetManager.finishLoading();

        for (UnitType type : UnitType.values()) {
            assetManager.get(type.texturePath, Texture.class).setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }

        for (ProjectileType type : ProjectileType.values()) {
            assetManager.get(type.texturePath, Texture.class).setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }


    }

    public TiledMap getMap()    { return assetManager.get(MAP, TiledMap.class); }


    public AssetManager getManager()  { return assetManager; }

    public void dispose() {
        assetManager.dispose();
    }


}
