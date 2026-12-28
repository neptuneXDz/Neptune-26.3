package me.alpha432.oyvey.mixin.crashguard;

import me.alpha432.oyvey.features.modules.misc.CrashGuardModule;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.resources.server.PackReloadConfig;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

/** Rejects oversized or structurally suspicious downloaded pack archives before reload. */
@Mixin(DownloadedPackSource.class)
public abstract class CrashGuardResourcePackMixin {
    @Inject(method = "loadRequestedPacks", at = @At("HEAD"), cancellable = true, require = 0)
    private void neptunia$preflightResourcePacks(List<PackReloadConfig.IdAndPath> requested,
            CallbackInfoReturnable<List<Pack>> cir) {
        if (requested == null) return;
        for (PackReloadConfig.IdAndPath pack : requested) {
            if (pack == null || !CrashGuardModule.allowResourcePack(pack.path())) {
                cir.setReturnValue(Collections.emptyList());
                return;
            }
        }
    }
}
