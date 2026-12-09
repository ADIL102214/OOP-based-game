package kopa.game;

import com.badlogic.gdx.math.MathUtils;

public class Tier1 extends Enemy{
    private static String[] walkSheets = {"tier1_1_walk.png", "tier1_2_walk.png", "tier1_3_walk.png"};
    private static String[] attackSheets = {"tier1_1_attack.png", "tier1_2_attack.png", "tier1_3_attack.png"};

    Tier1(float x, float y){
        this(x, y, MathUtils.random(0, walkSheets.length - 1));
    }

    Tier1(float x, float y, int random){
        super(x, y, 144, 142, 70, 300, walkSheets[random], 6, attackSheets[random], 5, 12);
    }
}
