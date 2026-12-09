package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter{
    private KOPA game;
    private Texture background;
    private Soldier soldier;

    private ArrayList<Weapon> weapons = new ArrayList<>();
    private int currentWeapon = 0;

    private Barricade barricade;

    private float fireTimer = 0;
    private static float FIRE_DURATION = 0.1f;

    private Texture bulletTexture;
    private ArrayList<Bullet> bullets = new ArrayList<>();

    private ArrayList<Enemy> enemies = new ArrayList<>();

    private BitmapFont font;
    private Texture panel;

    private Sound noBullet;

    private float spawnTimer = 0;
    private float spawnDelay = 3f;

    private int tier1Counter = 0;
    private int tier2Counter = 0;
    private int tier3Counter = 0;

    private boolean isPhase1 = false;
    private boolean isPhase2 = false;
    private boolean isPhase3 = false;

    private float messageTimer = 0;
    private static float MESSAGE_DURATION = 3f;

    public GameScreen(KOPA game){
        this.game = game;
        background = new Texture(Gdx.files.internal("background_lvl_1.jpg"));
        soldier = new Soldier();
        weapons.add(new AssaultRifle());
        bulletTexture = new Texture(Gdx.files.internal("bullet.png"));
        barricade = new Barricade(220, 120, 252-100, 126, 1600);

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
        Weapon weapon = weapons.get(currentWeapon);
        weapon.update(delta);
        if(Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && !weapon.notEmpty()){
            long id3 = noBullet.play(2f);
            noBullet.setPitch(id3, 0.8f);
        }
        if(Gdx.input.isButtonPressed(Input.Buttons.LEFT) && fireTimer <= -Math.max(FIRE_DURATION, weapon.getFireDelay()) && weapon.notEmpty()){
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
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)){
            currentWeapon = 0;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) && weapons.size() >= 2){
            currentWeapon = 1;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) && weapons.size() >= 3){
            currentWeapon = 2;
        }
        spawnTimer += delta;
        if(spawnTimer >= spawnDelay){
            if(tier1Counter < 7){
                isPhase1 = true;
                enemies.add(new Tier1(1300, MathUtils.random(0, 150)));
                tier1Counter++;
            }
            else if(tier1Counter < 13 || tier2Counter < 6){
                if(!isPhase2) {
                    isPhase2 = true;
                    weapons.add(new SMG());
                    messageTimer = MESSAGE_DURATION;
                }
                if(tier1Counter < 13){
                    enemies.add(new Tier1(1300, MathUtils.random(0, 150)));
                    tier1Counter++;
                }
                else if(tier2Counter < 6){
                    enemies.add(new Tier2(1300, MathUtils.random(0, 150)));
                    tier2Counter++;
                }
            }
            else if(tier2Counter < 12 || tier3Counter < 1){
                if(!isPhase3) {
                    isPhase3 = true;
                    weapons.add(new SniperRifle());
                    messageTimer = MESSAGE_DURATION;
                }
                if(tier2Counter < 12){
                    enemies.add(new Tier2(1300, MathUtils.random(0, 150)));
                    tier2Counter++;
                }
                else if(tier3Counter < 1){
                    enemies.add(new Tier3(1300, MathUtils.random(0, 150)));
                    tier3Counter++;
                }
            }
            spawnTimer = 0;
        }
        if(messageTimer > 0){
            messageTimer -= delta;
        }
        for(Enemy enemy : enemies){
            enemy.update(delta, barricade);
        }
        for(Enemy enemy : enemies){
            bullets.removeIf(b -> enemy.hit(b));
        }
        enemies.removeIf(e -> e.isDead());
        if(barricade.isDestroyed()){
            game.setScreen(new GameOverScreen(game));
        }
    }
    public void render(float delta){
        update(delta);
        if(game.getScreen() != this){
            dispose();
            return;
        }
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.draw(background, 0, 0, 1280, 720);
        barricade.draw(game.batch);
        boolean firing = fireTimer > 0;
        soldier.draw(game.batch, weapons.get(currentWeapon), firing);
        for(Bullet bullet : bullets){
            bullet.draw(game.batch, bulletTexture);
        }
        for(Enemy enemy : enemies){
            enemy.draw(game.batch);
        }
        game.batch.setColor(0, 0, 0, 0.2f);
        game.batch.draw(panel, 10+10, 590, 150, 85);
        game.batch.setColor(1, 1, 1, 1);
        Weapon weapon = weapons.get(currentWeapon);
        font.draw(game.batch, weapon.getName(), 62+10, 628+35);
        game.batch.draw(weapon.getIcon(), 40+10, 610, 91, 45);
        font.draw(game.batch, weapon.getMagazine() + "/" + weapon.getTotal(), 58+12, 610);
        if(messageTimer > 0){
            font.draw(game.batch, "New weapon is available!", 20, 570);
        }
        game.batch.end();
    }
    public void dispose() {
        background.dispose();
        soldier.dispose();
        for(Weapon weapon : weapons){
            weapon.dispose();
        }
        bulletTexture.dispose();
        for(Enemy enemy : enemies){
            enemy.dispose();
        }
        font.dispose();
        panel.dispose();
        noBullet.dispose();
    }
}
