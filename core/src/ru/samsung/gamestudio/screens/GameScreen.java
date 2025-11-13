package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.utils.Level;
import ru.samsung.gamestudio.utils.MapManager;
import ru.samsung.gamestudio.world.B2WorldManager;

public class GameScreen extends BaseScreen {

    private final B2WorldManager b2WorldManager;
    private MapManager mapManager;
    private OrthoCachedTiledMapRenderer mapRenderer;
    private Level level;

    public GameScreen(MyGdxGame myGdxGame) {
        super(myGdxGame);

        b2WorldManager = new B2WorldManager();
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    @Override
    public void show() {
        startGame();
    }

    @Override
    public void render(float delta) {

        b2WorldManager.stepWorld();
        myGdxGame.camera.update();

        ScreenUtils.clear(0, 0, 0, 0);

        mapRenderer.setView(myGdxGame.camera);
        mapRenderer.render();
        super.render(delta, false);
    }

    private void startGame() {
        loadLevel();
    }

    private void loadLevel() {
        mapManager = new MapManager(level.getPath());
        mapRenderer = new OrthoCachedTiledMapRenderer(mapManager.getMap(), mapManager.getTileScale());
        mapRenderer.setBlending(true);

        b2WorldManager.buildWorld(mapManager);

        for (Actor actor : b2WorldManager.getAllActors()) {
            baseStage.addActor(actor);
        }
    }

    private void clearLevel() {
        for (Actor actor : b2WorldManager.getAllActors()) {
            actor.remove();
        }
        b2WorldManager.clearWorld();
    }

    @Override
    public void dispose() {
        mapManager.dispose();
        mapRenderer.dispose();
        baseStage.dispose();
        b2WorldManager.dispose();
        super.dispose();
    }
}
