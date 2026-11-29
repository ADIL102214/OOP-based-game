package kopa.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter{
    private KOPA game;
    private Texture background;
    private Soldier soldier;
    private Weapon weapon;

    float fireTimer = 0;
    static float FIRE_DURATION = 0.1f;

    Texture bulletTexture;
    ArrayList<Bullet> bullets = new ArrayList<>();

    ArrayList<Enemy> enemies = new ArrayList<>();
    Texture barricadeTexture;

    public GameScreen(KOPA game){
        this.game = game;
        background = new Texture(Gdx.files.internal("background_lvl_1.jpg"));
        soldier = new Soldier();
        weapon = new AssaultRifle();
        bulletTexture = new Texture(Gdx.files.internal("bullet.png"));
        barricadeTexture = new Texture(Gdx.files.internal("barricade.png"));
        barricadeTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    public void update(float delta){
        weapon.update(delta);
        if(Gdx.input.isButtonPressed(Input.Buttons.LEFT) && fireTimer <= -FIRE_DURATION && weapon.notEmpty()){
            fireTimer = FIRE_DURATION ;
            bullets.add(weapon.createBullet(164, 114, soldier.getAimAngle()));
            weapon.shoot();
        }
        fireTimer -= delta*1.5f;
        for (Bullet bullet : bullets) {
            bullet.update(delta);
        }
        bullets.removeIf(b -> b.isOffScreen());
        if(Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.A)){
            soldier.aimUp(delta);
        }
        if(Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.D)){
            soldier.aimDown(delta);
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.E)){
            enemies.add(new Tier1(1300, MathUtils.random(10, 90)));
        }
        for(Enemy enemy : enemies){
            enemy.update(delta);
        }
        for(Enemy enemy : enemies){
            bullets.removeIf(b -> enemy.hit(b));
        }
        enemies.removeIf(e -> e.isDead());
    }
    public void render(float delta){
        update(delta);
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.draw(background, 0, 0, 1280, 720);
        game.batch.draw(barricadeTexture, 220, 15, 120, 63, 240, 126, 2, 2, 65,
            0, 0, barricadeTexture.getWidth(), barricadeTexture.getHeight(), false, false);
        boolean firing = fireTimer > 0;
        soldier.draw(game.batch, weapon, firing);
        for(Bullet bullet : bullets){
            bullet.draw(game.batch, bulletTexture);
        }
        for(Enemy enemy : enemies){
            enemy.draw(game.batch);
        }
        game.batch.end();
    }
    public void dispose() {
        background.dispose();
        soldier.dispose();
        weapon.dispose();
        bulletTexture.dispose();
        for(Enemy enemy : enemies){
            enemy.dispose();
        }
        barricadeTexture.dispose();
    }
}
