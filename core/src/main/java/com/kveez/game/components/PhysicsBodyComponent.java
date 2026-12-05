package com.kveez.game.components;

import com.artemis.Component;
import com.badlogic.gdx.physics.box2d.Body;

public class PhysicsBodyComponent extends Component {

    public Body body;
    public float radius;

    public PhysicsBodyComponent(){}

    public PhysicsBodyComponent (Body body, float radius){
        this.body = body;
        this.radius = radius;
    }

}
