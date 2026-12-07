package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.ScreenUtils;

public class GameOverScreen extends ScreenAdapter {
    private static final float WORLD_W = 1280;
    private static final float WORLD_H = 720;
    private static final String FONT_FILE = "myfont2.ttf";
    private static final String[] OPTIONS = {"RETRY", "EXIT"};

    private static final Color SELECTED_COLOR = new Color(1f, 1f, 1f, 1f);
    private static final Color NORMAL_COLOR = new Color(0.7f, 0.7f, 0.7f, 1f);

    private KOPA game;
    private Texture background;
    private Texture pixel;
    private BitmapFont titleFont;
    private BitmapFont optionFont;
    private GlyphLayout layout = new GlyphLayout();

    private int selected = 0;

    public GameOverScreen(KOPA game){
        this.game = game;

        background = new Texture(Gdx.files.internal("background_lvl_1.jpg"));
        background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_FILE));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;

        // Outlined title: dark fill, white border
        p.size = 140;
        p.color = new Color(0.1f, 0.1f, 0.1f, 1f);
        p.borderColor = Color.WHITE;
        p.borderWidth = 3;
        titleFont = generator.generateFont(p);

        // Options: white fill, black border
        p.size = 52;
        p.color = Color.WHITE;
        p.borderColor = Color.BLACK;
        p.borderWidth = 2;
        optionFont = generator.generateFont(p);

        generator.dispose();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color){
        font.setColor(color);
        layout.setText(font, text);
        font.draw(game.batch, text, WORLD_W / 2 - layout.width / 2, y);
    }

    private void drawBox(float x, float y, float w, float h){
        float t = 2;
        game.batch.setColor(1, 1, 1, 0.12f);
        game.batch.draw(pixel, x, y, w, h);
        game.batch.setColor(1, 1, 1, 0.9f);
        game.batch.draw(pixel, x, y, w, t);
        game.batch.draw(pixel, x, y + h - t, w, t);
        game.batch.draw(pixel, x, y, t, h);
        game.batch.draw(pixel, x + w - t, y, t, h);
        game.batch.setColor(1, 1, 1, 1);
    }

    private void update(){
        if(Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)){
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)){
            selected = (selected + 1) % OPTIONS.length;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)){
            if(selected == 0){
                game.setScreen(new GameScreen(game));
            }else{
                Gdx.app.exit();
            }
        }
    }

    @Override
    public void render(float delta){
        update();
        if(game.getScreen() != this){
            dispose();
            return;
        }
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.draw(background, 0, 0, WORLD_W, WORLD_H);

        // darken the background
        game.batch.setColor(0, 0, 0, 0.45f);
        game.batch.draw(pixel, 0, 0, WORLD_W, WORLD_H);
        game.batch.setColor(1, 1, 1, 1);

        drawCentered(titleFont, "GAME OVER", 480, Color.WHITE);

        for(int i = 0; i < OPTIONS.length; i++){
            float textY = 235 - i * 60;
            layout.setText(optionFont, OPTIONS[i]);
            if(i == selected){
                float boxW = layout.width + 50;
                float boxH = layout.height + 30;
                drawBox(WORLD_W / 2 - boxW / 2, textY - layout.height - 15, boxW, boxH);
            }
            drawCentered(optionFont, OPTIONS[i], textY, i == selected ? SELECTED_COLOR : NORMAL_COLOR);
        }
        game.batch.end();
    }

    @Override
    public void dispose(){
        background.dispose();
        pixel.dispose();
        titleFont.dispose();
        optionFont.dispose();
    }
}
