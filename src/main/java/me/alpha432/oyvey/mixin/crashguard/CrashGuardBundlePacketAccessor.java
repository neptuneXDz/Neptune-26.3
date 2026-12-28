package me.alpha432.oyvey.mixin.crashguard;

import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BundlePacket.class)
public interface CrashGuardBundlePacketAccessor {
    @Accessor("packets")
    Iterable<? extends Packet<?>> neptunia$getPackets();
}
