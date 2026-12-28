package me.alpha432.oyvey.mixin.crashguard;

import me.alpha432.oyvey.features.modules.misc.CrashGuardModule;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents excessive cosmetic particle allocation before it reaches the render queue. */
@Mixin(ParticleEngine.class)
public abstract class CrashGuardParticleMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void neptunia$limitParticleEffects(ParticleOptions options, double x, double y, double z,
            double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        if (!CrashGuardModule.allowParticleEffect()) cir.setReturnValue(null);
    }
}
