package HUD.main_menu;

import java.awt.*;

public enum Components {
    KEY_BINDS("Key Binds", Color.GRAY),
    ENUM_SETTING("enum", Color.LIGHT_GRAY),
    BOOLEAN_SETTING("bool", Color.LIGHT_GRAY),
    INTEGER_SETTING("int", Color.LIGHT_GRAY),
    WORLD("World", Color.GRAY),
    WORLD_NAME_LABEL("Insert World Name", Color.BLACK),
    WORLD_SEED_LABEL("Insert World Seed (leave empty for random)", Color.BLACK),
    PLAY("Play", Color.WHITE),
    CREATE_GAME("Create Game", Color.YELLOW),
    QUIT_GAME("Quit Game", Color.RED),
    OPTIONS("Options", Color.GRAY),
    CONFIRM_AND_CREATE_WORLD("Confirm and Create World", new Color(20, 200, 20)),
    CANCEL("Cancel", new Color(198, 1, 1)),
    RESUME_GAME("Resume Game", new Color(20, 200, 20)),
    HOW_TO_PLAY("How To Play", new Color(200, 200, 50)),
    SAVE_AND_QUIT("Save & Quit to Main Menu", new Color(198, 1, 1));

    public final String name;
    public final  Color backgroundColor;

    Components(String name, Color backgroundColor) {
        this.name = name;
        this.backgroundColor = backgroundColor;

    }
}
