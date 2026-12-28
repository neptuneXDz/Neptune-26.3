package me.alpha432.oyvey.mixin.crashguard;

import me.alpha432.oyvey.features.modules.misc.CrashGuardNetworkBudget;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caps only the local embedded-projectile render loop, not entity/game state. */
@Mixin({ArrowLayer.class, BeeStingerLayer.class})
public abstract class CrashGuardProjectileRenderMixin {
    @Inject(method = "numStuck", at = @At("RETURN"), cancellable = true)
    private void neptunia$capEmbeddedProjectiles(AvatarRenderState state,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(CrashGuardNetworkBudget.capEmbeddedProjectiles(cir.getReturnValue()));
    }
}
