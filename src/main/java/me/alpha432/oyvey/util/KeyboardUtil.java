package me.alpha432.oyvey.util;

import com.mojang.blaze3d.platform.InputConstants;
import me.alpha432.oyvey.features.settings.Bind;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KeyboardUtil {
    public static String getKeyName(int key, boolean mouse) {
        return getKeyName(mouse ? Bind.mouse(key) : Bind.keyboard(key));
    }

    public static String getKeyName(Bind bind) {
        if (bind.isEmpty()) return "NONE";
        if (bind.isMouse()) return "MOUSE" + (-bind.getKey() - 1);
        return getKeyName(InputConstants.getKey(new KeyEvent(bind.getKey(), 0, 0)));
    }

    public static String getKeyName(InputConstants.Key key) {
        return key.getName()
                .replace("key.mouse.", "")
                .replace("key.keyboard.", "")
                .replace(".", "_")
                .toUpperCase(Locale.ROOT);
    }

    public static Bind getBind(String name) {
        String lowercaseName = name.toLowerCase(Locale.ROOT).replace("_", ".");
        if (lowercaseName.startsWith("mouse")) {
            try {
                int button = Integer.parseInt(lowercaseName.substring(5));
                if (button < 1) return null;
                return new Bind(-button - 1);
            } catch (Exception e) {
                return null;
            }
        }

        try {
            InputConstants.Key key = InputConstants.getKey("key.keyboard." + lowercaseName);
            return new Bind(key.getValue());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public static Iterable<String> iterateKeys() {
        List<String> keys = new ArrayList<>();
        for (int key = InputConstants.KEY_A; key <= InputConstants.KEY_Z; key++)
            keys.add(getKeyName(InputConstants.Type.KEYBOARD.getOrCreate(key)));
        for (int key = InputConstants.KEY_1; key <= InputConstants.KEY_0; key++)
            keys.add(getKeyName(InputConstants.Type.KEYBOARD.getOrCreate(key)));
        for (int key : new int[]{InputConstants.KEY_SPACE, InputConstants.KEY_RETURN, InputConstants.KEY_ESCAPE,
                InputConstants.KEY_TAB, InputConstants.KEY_BACKSPACE, InputConstants.KEY_DELETE,
                InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT, InputConstants.KEY_LCONTROL,
                InputConstants.KEY_RCONTROL, InputConstants.KEY_LEFT, InputConstants.KEY_RIGHT,
                InputConstants.KEY_UP, InputConstants.KEY_DOWN})
            keys.add(getKeyName(InputConstants.Type.KEYBOARD.getOrCreate(key)));
        for (int i = 1; i <= 9; i++) {
            keys.add("MOUSE" + i);
        }
        return keys;
    }
}
