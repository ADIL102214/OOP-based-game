package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Enemy {
    private Texture walkSheet;
    private Animation<TextureRegion> walkAnimation;
    private float stateTime = 0;

    private Texture attackSheet;
    private Animation<TextureRegion> attackAnimation;
    private boolean attacking;
    private float damage;

    private float x;
    private float y;
    private float width;
    private float height;
    private float speed;
    private float health;

    Enemy(float x, float y, float width, float height, float speed, float health, String walkFile, int walkFrames, String attackFile, int attackFrames, float damage){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.health = health;
        this.damage = damage;

        walkSheet = new Texture(Gdx.files.internal(walkFile));
        walkSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        TextureRegion[][] walkFrame = TextureRegion.split(walkSheet, walkSheet.getWidth()/walkFrames, walkSheet.getHeight());
        walkAnimation = new Animation<>(0.2f, walkFrame[0]);

        attackSheet = new Texture(Gdx.files.internal(attackFile));
        attackSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        TextureRegion[][] attackFrame = TextureRegion.split(attackSheet, attackSheet.getWidth() / attackFrames, attackSheet.getHeight());
        attackAnimation = new Animation<>(0.17f, attackFrame[0]);
    }

    void update(float delta, Barricade barricade){
        stateTime += delta;
        if(x <= 300){
            attacking = true;
        }
        if(attacking) {
            barricade.takeDamage(damage*delta);
        }else{
            this.x -= speed * delta - 0.2f;
        }
    }

    void takeDamage(float amount) {
        health -= amount;
    }

    boolean isDead() {
        return health <= 0;
    }

    boolean hit(Bullet bullet) {
        Rectangle enemyRect = new Rectangle(x + width*0.2f, y, width*0.6f, height*0.6f);
        Rectangle bulletRect = new Rectangle(bullet.getX()+110, bullet.getY(), 1, 1);
        if (enemyRect.overlaps(bulletRect)) {
            if (bullet.getY() > y + height*0.7f) {
                takeDamage(bullet.getDamage()*2f);
            }else{
                takeDamage(bullet.getDamage());
            }
            return true;
        }
        return false;
    }

    boolean hit(Barricade barricade) {
        Rectangle enemyRect = new Rectangle(x, y, width*0.65f, height);
        return enemyRect.overlaps(barricade.getRect());
    }

    void draw(SpriteBatch batch){
        TextureRegion frame;
        if(attacking){
            frame = attackAnimation.getKeyFrame(stateTime, true);
        }else{
            frame = walkAnimation.getKeyFrame(stateTime, true);
        }
        batch.draw(frame, x, y, width, height);
    }

    void dispose(){
        walkSheet.dispose();
        attackSheet.dispose();
    }

}
