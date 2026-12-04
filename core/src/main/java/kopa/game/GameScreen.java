package kopa.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter{
    private KOPA game;
    private Texture background;
    private Soldier soldier;
    private Weapon weapon;
    private Barricade barricade;

    float fireTimer = 0;
    static float FIRE_DURATION = 0.1f;

    Texture bulletTexture;
    ArrayList<Bullet> bullets = new ArrayList<>();

    ArrayList<Enemy> enemies = new ArrayList<>();

    private BitmapFont font;
    private Texture panel;

    private Sound noBullet;

    float spawnTimer = 0;
    float spawnDelay = 3f;

    int tier1_counter = 0;
    int tier2_counter = 0;
    int tier3_counter = 0;

    boolean isPhase1 = false;
    boolean isPhase2 = false;
    boolean isPhase3 = false;

    public GameScreen(KOPA game){
        this.game = game;
        background = new Texture(Gdx.files.internal("background_lvl_1.jpg"));
        soldier = new Soldier();
        weapon = new AssaultRifle();
        bulletTexture = new Texture(Gdx.files.internal("bullet.png"));
        barricade = new Barricade(220, 120, 252-100, 126, 600);

        font = new BitmapFont();
        font.getData().setScale(1f);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        panel = new Texture(pixmap);
        pixmap.dispose();

        noBullet = Gdx.audio.newSound(Gdx.files.internal("empty_magazine.mp3"));
    }

    public void update(float delta){
        weapon.update(delta);
        if(Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && !weapon.notEmpty()){
            long id3 = noBullet.play(2f);
            noBullet.setPitch(id3, 0.8f);
        }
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
        if(Gdx.input.isKeyJustPressed(Input.Keys.R)){
            weapon.startReload();
        }
        spawnTimer += delta;
        if(spawnTimer >= spawnDelay){
            if(tier1_counter < 5){
                isPhase1 = true;
                enemies.add(new Tier1(1300, MathUtils.random(0, 150)));
                tier1_counter++;
            }
            else if(tier1_counter < 8 || tier2_counter < 1){
                isPhase2 = true;
                if(tier1_counter < 8){
                    enemies.add(new Tier1(1300, MathUtils.random(0, 150)));
                    tier1_counter++;
                }
                else if(tier2_counter < 1){
                    enemies.add(new Tier2(1300, MathUtils.random(0, 150)));
                    tier2_counter++;
                }
            }
            else if(tier2_counter < 4 || tier3_counter < 1){
                isPhase3 = true;
                if(tier2_counter < 4){
                    enemies.add(new Tier2(1300, MathUtils.random(0, 150)));
                    tier2_counter++;
                }
                else if(tier3_counter < 1){
                    enemies.add(new Tier3(1300, MathUtils.random(0, 150)));
                    tier3_counter++;
                }
            }
            spawnTimer = 0;
        }
        for(Enemy enemy : enemies){
            enemy.update(delta, barricade);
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
        barricade.draw(game.batch);
        boolean firing = fireTimer > 0;
        soldier.draw(game.batch, weapon, firing);
        for(Bullet bullet : bullets){
            bullet.draw(game.batch, bulletTexture);
        }
        for(Enemy enemy : enemies){
            enemy.draw(game.batch);
        }
        game.batch.setColor(0, 0, 0, 0.2f);
        game.batch.draw(panel, 10+10, 590, 150, 85);
        game.batch.setColor(1, 1, 1, 1);
        font.draw(game.batch, "M4A1", 62+10, 628+35);
        game.batch.draw(weapon.getIcon(), 40+10, 610, 91, 45);
        font.draw(game.batch, weapon.getMagazine() + "/" + weapon.getTotal(), 58+12, 610);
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
    }
}
