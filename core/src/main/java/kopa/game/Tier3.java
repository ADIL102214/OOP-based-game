package kopa.game;

import com.badlogic.gdx.math.MathUtils;

public class Tier3 extends Enemy{
    private static String[] walkSheets = {"tier3_1_walk.png"};//, "tier3_2_walk.png", "tier3_3_walk.png"};
    private static String[] attackSheets = {"tier3_1_attack.png"};//, "tier3_2_attack.png", "tier3_3_attack.png"};

    Tier3(float x, float y){
        this(x, y, MathUtils.random(0, walkSheets.length - 1));
    }

    Tier3(float x, float y, int random){
        super(x, y, 216, 213, 30, 2000, walkSheets[random], 6, attackSheets[random], 5, 60);
    }
}
