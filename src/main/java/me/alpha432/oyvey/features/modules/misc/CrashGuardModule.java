package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.system.Subscribe;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.network.protocol.Packet;

/**
 * First-stage CrashGuard: limits cosmetic particle and sound traffic only.
 * Gameplay, movement, inventory, chunk and control packets are never rate-limited.
 */
public final class CrashGuardModule extends Module {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static volatile CrashGuardModule instance;

    public final Setting<Integer> particlePackets = num("ParticlePacketsPerSecond", 160, 10, 2000);
    public final Setting<Integer> soundPackets = num("SoundPacketsPerSecond", 100, 10, 1000);
    public final Setting<Integer> particleEffects = num("ParticleEffectsPerSecond", 3000, 100, 20000);

    private long packetWindowStart;
    private int particlePacketCount;
    private int soundPacketCount;
    private long effectWindowStart;
    private int particleEffectCount;

    public CrashGuardModule() {
        super("CrashGuard", "Limits cosmetic packet and particle floods without blocking gameplay packets", Category.MISC);
        instance = this;
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        Packet<?> packet = event.getPacket();
        if (packet == null) return;

        String packetName = packet.getClass().getSimpleName();
        if (packetName.contains("Particle")) {
            if (!allowPacket(true)) event.cancel();
        } else if (packetName.contains("Sound")) {
            if (!allowPacket(false)) event.cancel();
        }
    }

    private synchronized boolean allowPacket(boolean particle) {
        long now = System.nanoTime();
        if (packetWindowStart == 0L || now - packetWindowStart >= WINDOW_NANOS || now < packetWindowStart) {
            packetWindowStart = now;
            particlePacketCount = 0;
            soundPacketCount = 0;
        }

        if (particle) {
            if (particlePacketCount >= particlePackets.getValue()) return false;
            particlePacketCount++;
        } else {
            if (soundPacketCount >= soundPackets.getValue()) return false;
            soundPacketCount++;
        }
        return true;
    }

    /** Called by the particle-engine mixin before allocating a cosmetic particle. */
    public static boolean allowParticleEffect() {
        CrashGuardModule guard = instance;
        if (guard == null || !guard.isEnabled()) return true;
        return guard.allowParticleEffectInternal();
    }

    private synchronized boolean allowParticleEffectInternal() {
        long now = System.nanoTime();
        if (effectWindowStart == 0L || now - effectWindowStart >= WINDOW_NANOS || now < effectWindowStart) {
            effectWindowStart = now;
            particleEffectCount = 0;
        }
        if (particleEffectCount >= particleEffects.getValue()) return false;
        particleEffectCount++;
        return true;
    }

    @Override
    public void onDisable() {
        synchronized (this) {
            packetWindowStart = 0L;
            particlePacketCount = 0;
            soundPacketCount = 0;
            effectWindowStart = 0L;
            particleEffectCount = 0;
        }
    }
}
