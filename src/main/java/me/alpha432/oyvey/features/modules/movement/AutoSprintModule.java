package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class AutoSprintModule extends Module {
    private final Setting<Boolean> omniDirectional = bool("OmniDirectional", false);

    public AutoSprintModule() {
        super("AutoSprint", "Automatically sprints while moving", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (nullCheck()) return;

        if (mc.player.isFallFlying() || mc.player.getAbilities().flying
                || mc.player.isPassenger() || mc.player.isUsingItem()
                || mc.player.isCrouching() || mc.player.horizontalCollision) {
            return;
        }

        boolean forward = mc.options.keyUp.isDown();
        boolean moving = forward || (omniDirectional.getValue()
                && (mc.options.keyDown.isDown() || mc.options.keyLeft.isDown()
                || mc.options.keyRight.isDown()));

        if (moving && mc.player.getFoodData().getFoodLevel() > 6
                && !mc.player.isSprinting()) {
            mc.player.setSprinting(true);
        }
    }
}
