package kopa.game;

public class AssaultRifle extends Weapon{
    public AssaultRifle(){
        super("upper.png", "firing_upper_cut_final.png","m4.mp3", 3, 30, 150, 1.5f, "reload_sheet_aligned_6.png", "icon_assault.png");
    }
    String getName(){
        return "M4A1";
    }
    Bullet createBullet(float x, float y, float angle){
        return new Bullet(x, y, angle,30,  1800);
    }
}
