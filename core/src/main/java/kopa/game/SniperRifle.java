package kopa.game;

public class SniperRifle extends Weapon{
    public SniperRifle(){
        super("upper_sniper.png", "firing_upper_sniper.png","m4.mp3", 2, 5, 15, 2.5f, "reload_sheet_sniper.png", "icon_sniper.png");
    }
    String getName(){
        return "M7000";
    }
    Bullet createBullet(float x, float y, float angle){
        return new Bullet(x, y, angle, 120, 3500);
    }
    float getFireDelay(){
        return 0.7f;
    }

}
