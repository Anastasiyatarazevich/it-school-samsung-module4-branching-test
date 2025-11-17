package ru.samsung.gamestudio.objects.characters;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import ru.samsung.gamestudio.game.GameResources;
import ru.samsung.gamestudio.objects.PhysicalObject;
import ru.samsung.gamestudio.utils.TextureLoader;

import static ru.samsung.gamestudio.game.GameSettings.*;

public class Player extends PhysicalActor implements Disposable {

    private enum State {JUMPING, IDLE, RUNNING, ATTACKING}

    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> jumpAnimation;
    private Animation<TextureRegion> attackAnimation;
    private TextureRegionDrawable drawable;

    private final float tileScale;

    private float timer;
    private State state;
    private int leftLives;
    private boolean needToBeSwapped;

    public Player(World world, Rectangle bounds, float tileScale) {
        this.tileScale = tileScale;

        setPhysicalObject(
                new PhysicalObject.PhysicalObjectBuilder(world, BodyDef.BodyType.DynamicBody)
                        .addCircularFixture(bounds.getHeight() / 2, PLAYER_BIT)
                        .setInitialPosition(bounds.x + bounds.getWidth() / 2, bounds.y + bounds.getHeight() / 2)
                        .build(this)
        );

        createAnimations();
        timer = 0;
        state = State.IDLE;
        leftLives = PLAYER_LIVES;
        setSize(bounds.getWidth() * 2 * tileScale, bounds.getHeight() * tileScale);
    }

    private void createAnimations() {
        Texture texture = TextureLoader.loadTexture(GameResources.PLAYER_TILESET_PATH, "Player");
        Array<TextureRegion> frames = new Array<>();
        drawable = new TextureRegionDrawable();
        setDrawable(drawable);

        for (int i = 0; i < 5; i++) {
            frames.add(new TextureRegion(texture, 64 * i, 4 * 40, 64, 40));
        }

        idleAnimation = new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
        frames.clear();

        for (int i = 0; i < 6; i++) {
            frames.add(new TextureRegion(texture, 64 * i, 0, 64, 40));
        }

        runAnimation = new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
        frames.clear();

        for (int i = 0; i < 3; i++) {
            frames.add(new TextureRegion(texture, 64 * i, 40, 64, 40));
        }

        jumpAnimation = new Animation<>(0.15f, frames, Animation.PlayMode.NORMAL);
        frames.clear();

        for (int i = 0; i < 3; i++) {
            frames.add(new TextureRegion(texture, 64 * i, 3 * 40, 64, 40));
        }

        attackAnimation = new Animation<>(0.15f, frames, Animation.PlayMode.NORMAL);
    }

    private void setAppropriateDrawable(float delta) {
        TextureRegion region;

        switch (state) {
            case RUNNING: {
                region = runAnimation.getKeyFrame(timer, true);
                break;
            }
            case JUMPING: {
                region = jumpAnimation.getKeyFrame(timer, false);
                break;
            }
            case ATTACKING: {
                region = attackAnimation.getKeyFrame(timer, false);
                break;
            }
            default:
                region = idleAnimation.getKeyFrame(timer, true);
        }

        if (needToBeSwapped != region.isFlipX())
            region.flip(true, false);

        timer += delta;
        drawable.setRegion(region);
    }

    public void moveLeft() {
        if (state == State.ATTACKING && !attackAnimation.isAnimationFinished(timer)) {
            return;
        }

        getPhysicalObject().getBody().applyForceToCenter(
                new Vector2(-10f, 0), true
        );

        needToBeSwapped = true;
        state = State.RUNNING;
    }

    public void moveRight() {
        if (state == State.ATTACKING && !attackAnimation.isAnimationFinished(timer)) {
            return;
        }

        getPhysicalObject().getBody().applyForceToCenter(
                new Vector2(6f, 0), true
        );

        needToBeSwapped = false;
        state = State.RUNNING;
    }

    public void moveUp() {
        getPhysicalObject().getBody().setLinearVelocity(
                new Vector2(getPhysicalObject().getBody().getLinearVelocity().x, 5f)
        );

        state = State.JUMPING;
        timer = 0;
    }

    public void attack() {
        state = State.ATTACKING;
        timer = 0;
    }

    @Override
    public void act(float delta) {
        setAppropriateDrawable(delta);
        if (
                state == State.RUNNING
                && getPhysicalObject().getBody().getLinearVelocity().y == 0
                && getPhysicalObject().getBody().getLinearVelocity().x == 0
                || state == State.ATTACKING && attackAnimation.isAnimationFinished(timer)
                || state == State.JUMPING && jumpAnimation.isAnimationFinished(timer)
        ) {
            state = State.IDLE;
        }

        setPosition(
                (getPhysicalObject().getBody().getPosition().x) / SCALE * tileScale - getWidth() / 2,
                (getPhysicalObject().getBody().getPosition().y) / SCALE * tileScale - getHeight() / 1.5f
        );
    }

    @Override
    public void dispose() {
        idleAnimation.getKeyFrame(0).getTexture().dispose();
    }
}
