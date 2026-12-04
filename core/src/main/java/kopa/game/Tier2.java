package kopa.game;

import com.badlogic.gdx.math.MathUtils;

public class Tier2 extends Enemy{
    private static String[] walkSheets = {"tier2_1_walk.png", "tier2_2_walk.png", "tier2_3_walk.png"};
    private static String[] attackSheets = {"tier2_1_attack.png", "tier2_2_attack.png", "tier2_3_attack.png"};

    Tier2(float x, float y){
        this(x, y, MathUtils.random(0, walkSheets.length - 1));
    }

    Tier2(float x, float y, int random){
        super(x, y, 144, 142, 45, 240, walkSheets[random], 6, attackSheets[random], 5, 14);
    }
}
