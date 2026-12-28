package me.alpha432.oyvey.mixin.crashguard;

import me.alpha432.oyvey.features.modules.misc.CrashGuardModule;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Validates resolved sound values and bounds sound-channel work. */
@Mixin(SoundEngine.class)
public abstract class CrashGuardSoundMixin {
    @Inject(method = "play", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getVolume()F",
            ordinal = 0), cancellable = true, require = 0)
    private void neptunia$guardSound(SoundInstance sound,
            CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (!CrashGuardModule.allowSound(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }
}
