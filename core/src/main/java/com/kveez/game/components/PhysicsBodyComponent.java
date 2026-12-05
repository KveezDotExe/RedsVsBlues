package com.kveez.game.components;

import com.artemis.Component;
import com.badlogic.gdx.physics.box2d.Body;

public class PhysicsBodyComponent extends Component {

    public Body body;

    public PhysicsBodyComponent(){}

    public PhysicsBodyComponent (Body body){
        this.body = body;
    }

}
