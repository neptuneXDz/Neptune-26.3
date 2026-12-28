package me.alpha432.oyvey.mixin.crashguard;

import me.alpha432.oyvey.features.modules.misc.CrashGuardModule;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes excessive firework emitters before they can spawn their spark bursts. */
@Mixin(targets = "net.minecraft.client.particle.FireworkParticles$Starter")
public abstract class CrashGuardFireworkMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void neptunia$guardFireworkBurst(CallbackInfo ci) {
        if (!CrashGuardModule.allowFireworkBurst()) {
            ((Particle) (Object) this).remove();
            ci.cancel();
        }
    }
}
