package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public abstract class Weapon {
    private Texture upper;
    private Texture upperFire;
    private Sound sound;

    private float pitch;

    private int magazine;
    private int magazineSize;
    private int total;
    private float reloadTimer = 0;
    private float reloadDuration;
    private Texture reloadSheet;
    private Animation<TextureRegion> reloadAnimation;

    private Texture icon;

    private Sound reloadSound;

    Weapon(String upperFile, String upperFireFile, String soundFile, float pitch, int magazineSize, int total, float reloadDuration, String reloadFile, String iconFile){
        upper = new Texture(Gdx.files.internal(upperFile));
        upper.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        upperFire = new Texture(Gdx.files.internal(upperFireFile));
        upperFire.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        sound = Gdx.audio.newSound(Gdx.files.internal(soundFile));
        this.pitch = pitch;

        this.magazine = magazineSize;
        this.magazineSize = magazineSize;
        this.total = total;
        this.reloadDuration = reloadDuration;
        reloadSheet = new Texture(Gdx.files.internal(reloadFile));
        reloadSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        TextureRegion[][] frames = TextureRegion.split(reloadSheet, reloadSheet.getWidth()/6, reloadSheet.getHeight());
        reloadAnimation = new Animation<>(reloadDuration / 5.1f, frames[0]);

        icon = new Texture(Gdx.files.internal(iconFile));
        icon.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        reloadSound = Gdx.audio.newSound(Gdx.files.internal("reload_sound.mp3"));
    }
    abstract String getName();

    Texture getUpper(){
        return upper;
    }

    Texture getUpperFire(){
        return upperFire;
    }

    int getMagazine(){
        return magazine;
    }
    int getTotal(){
        return total;
    }
    Texture getIcon(){
        return icon;
    }

    void startReload(){
        if(isReloading() || magazine == magazineSize || total == 0){
            return;
        }
        reloadTimer = reloadDuration;
        long id2 = reloadSound.play(1f);
        reloadSound.setPitch(id2, 0.9f);
    }

    void shoot(){
        long id = sound.play(1.0f);
        sound.setPitch(id, pitch);
        this.magazine--;
        if(magazine == 0){
            startReload();
        }
    }

    boolean notEmpty(){
        if(magazine == 0 || reloadTimer > 0){
            return false;
        }
        return true;
    }

    boolean isReloading(){
        return reloadTimer > 0;
    }

    float getFireDelay(){
        return 0;
    }

    void update(float delta){
        if(reloadTimer > 0){
            reloadTimer -= delta;
            if(reloadTimer <= 0){
                int needed = magazineSize - magazine;
                int bullets = Math.min(needed, total);
                magazine += bullets;
                total -= bullets;
            }
        }
    }

    void drawReload(SpriteBatch batch, float x, float y){
        TextureRegion frame = reloadAnimation.getKeyFrame((reloadDuration - reloadTimer)*2.3f, false);
        batch.draw(frame, x, y, 200, 200);
    }

    abstract Bullet createBullet(float x, float y, float angle);

    public void dispose(){
        sound.dispose();
        upper.dispose();
        upperFire.dispose();
        reloadSheet.dispose();
        icon.dispose();
        reloadSound.dispose();
    }
}
