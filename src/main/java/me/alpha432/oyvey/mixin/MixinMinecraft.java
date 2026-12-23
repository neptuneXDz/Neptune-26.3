package me.alpha432.oyvey.mixin;

import me.alpha432.oyvey.ducks.render.IMinecraftAccess;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MixinMinecraft extends IMinecraftAccess {
    @Override
    @Accessor("rightClickDelay")
    void neptunia$setRightClickDelay(int value);
}
