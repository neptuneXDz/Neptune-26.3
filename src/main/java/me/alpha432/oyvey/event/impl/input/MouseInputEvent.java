package me.alpha432.oyvey.event.impl.input;

import com.mojang.blaze3d.platform.InputConstants;

import me.alpha432.oyvey.event.Event;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MouseInputEvent extends Event {
    private static final Set<Integer> PRESSED_BUTTONS = ConcurrentHashMap.newKeySet();

    private final int button;
    private final int action;

    public MouseInputEvent(int button, int action) {
        this.button = button;
        this.action = action;
        if (action == InputConstants.PRESS) PRESSED_BUTTONS.add(button);
        else if (action == InputConstants.RELEASE) PRESSED_BUTTONS.remove(button);
    }

    public static boolean isButtonDown(int button) {
        return PRESSED_BUTTONS.contains(button);
    }

    public int getButton() { return button; }
    public int getAction() { return action; }
}
