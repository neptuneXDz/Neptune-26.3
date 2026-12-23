package me.alpha432.oyvey.mixin.render;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Kept as an extension point; 3D events are now emitted from LevelRenderer.submitFeatures.
 */
@Mixin(GameRenderer.class)
public class MixinGameRenderer {
}
