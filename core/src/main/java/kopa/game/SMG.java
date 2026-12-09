package kopa.game;

public class SMG extends Weapon{
    public SMG(){
        super("upper_smg.png", "firing_upper_smg.png","m4.mp3", 3, 30, 150, 1.2f, "reload_sheet_smg.png", "icon_smg.png");
    }
    String getName(){
        return "UMP";
    }
    Bullet createBullet(float x, float y, float angle){
        return new Bullet(x, y, angle, 20,2000);
    }
}
