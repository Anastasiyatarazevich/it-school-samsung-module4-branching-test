package ru.samsung.gamestudio.ui.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import ru.samsung.gamestudio.ui.UiComponent;
import ru.samsung.gamestudio.ui.components.MobileController;


public class GameUi extends UiComponent {

    public MobileController mobileController;

    public GameUi(Skin skin) {
        if (Gdx.app.getType() == Application.ApplicationType.Android) {
            mobileController = new MobileController(skin);
            addActor(mobileController);
        }
    }
}
