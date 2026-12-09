package kopa.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.ScreenUtils;

public class MenuScreen extends ScreenAdapter {
    private static final float WORLD_W = 1280;
    private static final float WORLD_H = 720;
    private static final String FONT_FILE = "myfont2.ttf";
    private static final String[] OPTIONS = {"START GAME", "KEYMAP", "EXIT"};

    private static final Color SELECTED_COLOR = new Color(1f, 1f, 1f, 1f);
    private static final Color NORMAL_COLOR = new Color(0.6f, 0.6f, 0.6f, 1f);
    private static final Color TITLE_COLOR = new Color(0.97f, 0.1f, 0.1f, 1f);

    private KOPA game;
    private Texture background;
    private Texture keymapImage;
    private BitmapFont titleFont;
    private BitmapFont optionFont;
    private BitmapFont hintFont;
    private GlyphLayout layout = new GlyphLayout();

    private int selected = 0;
    private boolean showKeymap = false;

    public MenuScreen(KOPA game){
        this.game = game;

        background = new Texture(Gdx.files.internal("background_lvl_1.jpg"));
        background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        keymapImage = new Texture(Gdx.files.internal("keymap.png"));
        keymapImage.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_FILE));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;
        p.color = Color.YELLOW;
        p.borderColor = Color.BLACK;

        p.size = 150;
        p.borderWidth = 4;
        titleFont = generator.generateFont(p);

        p.size = 52;
        p.borderWidth = 2;
        optionFont = generator.generateFont(p);

        p.size = 28;
        p.borderWidth = 1;
        hintFont = generator.generateFont(p);

        generator.dispose();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color){
        font.setColor(color);
        layout.setText(font, text);
        font.draw(game.batch, text, WORLD_W / 2 - layout.width / 2, y);
    }

    private void update(){
        if(showKeymap){
            if(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)){
                showKeymap = false;
            }
            return;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)){
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)){
            selected = (selected + 1) % OPTIONS.length;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)){
            if(selected == 0){
                game.setScreen(new GameScreen(game));
                dispose();
            }else if(selected == 1){
                showKeymap = true;
            }else{
                Gdx.app.exit();
            }
        }
    }

    @Override
    public void render(float delta){
        update();
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        if(showKeymap){
            game.batch.draw(keymapImage, 0, 0, WORLD_W, WORLD_H);
            drawCentered(hintFont, "Press Esc or Enter to go back", 50, SELECTED_COLOR);
        }else{
            game.batch.draw(background, 0, 0, WORLD_W, WORLD_H);
            drawCentered(titleFont, "KOPA", 560, TITLE_COLOR);
            for(int i = 0; i < OPTIONS.length; i++){
                Color c = (i == selected) ? SELECTED_COLOR : NORMAL_COLOR;
                drawCentered(optionFont, OPTIONS[i], 250 - i * 65, c);
            }
        }
        game.batch.end();
    }

    @Override
    public void dispose(){
        background.dispose();
        keymapImage.dispose();
        titleFont.dispose();
        optionFont.dispose();
        hintFont.dispose();
    }
}
