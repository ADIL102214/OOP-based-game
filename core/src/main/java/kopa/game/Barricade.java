package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Barricade {
    private Texture[] textures = new Texture[9];

    private float x;
    private float y;
    private float width;
    private float height;
    private float health;
    private float maxHealth;

    Barricade(float x, float y, float width, float height, float health){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.health = health;
        this.maxHealth = health;

        String[] files = {"barricade.png", "barricade_25.png", "barricade_50.png", "barricade_75.png", "barricade_95.png"};
        for(int i = 0; i < 9; i++){
            textures[i] = new Texture(Gdx.files.internal("barricade_" + i + ".png"));
            textures[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
    }

    Rectangle getRect(){
        return new Rectangle(x, y, width, height);
    }

    void takeDamage(float amount) {
        health -= amount;
    }

    boolean isDestroyed() {
        return health <= 0;
    }




    void draw(SpriteBatch batch){
        float p = health / maxHealth;
        int stage;
        if(p > 0.875f){
            stage = 0;
        }else if(p > 0.75f){
            stage = 1;
        }else if(p > 0.625f){
            stage = 2;
        }else if(p > 0.5f){
            stage = 3;
        }else if(p > 0.375f){
            stage = 4;
        }else if(p > 0.25f){
            stage = 5;
        }else if(p > 0.175f){
            stage = 6;
        }else if(p > 0.1f){
            stage = 7;
        }else{
            stage = 8;
        }
        batch.draw(textures[stage], x, y, 120, 63, width, height, 2, 2, 60,
            0, 0, textures[stage].getWidth(), textures[stage].getHeight(), false, false);
    }

    void dispose(){
        for(Texture t : textures){
            t.dispose();
        }
    }
}
