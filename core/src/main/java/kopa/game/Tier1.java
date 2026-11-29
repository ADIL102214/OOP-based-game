package kopa.game;

public class Tier1 extends Enemy{
    Tier1(float x, float y){
        //private String[] Sheets = {};
        super(x, y, 180-(18*2), 178-(17.8f*2f), 60, 60, "tier1_1_walk.png", 6, "tier1_1_attack.png", 10, 2);
    }
}
