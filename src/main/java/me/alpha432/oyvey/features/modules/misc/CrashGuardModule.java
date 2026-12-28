package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.system.Subscribe;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.phys.Vec3;

/**
 * Local-only crash protection. Cosmetic work is rate-limited; malformed numeric
 * values are rejected before they reach render/audio code. Gameplay packets are
 * not subject to a generic packet-rate limiter.
 */
public final class CrashGuardModule extends Module {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static volatile CrashGuardModule instance;

    public final Setting<Integer> particlePackets = num("ParticlePacketsPerSecond", 160, 10, 2000);
    public final Setting<Integer> soundPackets = num("SoundPacketsPerSecond", 100, 10, 1000);
    public final Setting<Integer> particleEffects = num("ParticleEffectsPerSecond", 3000, 100, 20000);
    public final Setting<Integer> chatMessages = num("ChatMessagesPerSecond", 30, 5, 300);
    public final Setting<Integer> explosionEffects = num("ExplosionEffectsPerSecond", 120, 10, 2000);
    public final Setting<Integer> maxExplosionBlocks = num("MaxExplosionBlockChanges", 4096, 64, 65536);
    public final Setting<Integer> maxTextNodes = num("MaxTextComponentNodes", 2048, 64, 16384);
    public final Setting<Integer> maxTextDepth = num("MaxTextComponentDepth", 64, 8, 256);
    public final Setting<Integer> maxTextCharacters = num("MaxTextCharacters", 32768, 1024, 262144);
    public final Setting<Integer> maxPackEntries = num("MaxResourcePackEntries", 4096, 128, 16384);
    public final Setting<Integer> maxPackMiB = num("MaxResourcePackMiB", 256, 16, 1024);
    public final Setting<Integer> uiPackets = num("UiPacketsPerSecond", 120, 10, 1000);
    public final Setting<Integer> mapPackets = num("MapPacketsPerSecond", 20, 1, 200);

    private long packetWindowStart;
    private int particlePacketCount;
    private int soundPacketCount;
    private int chatCount;
    private int explosionEffectCount;
    private long effectWindowStart;
    private int particleEffectCount;
    private long uiWindowStart;
    private int uiPacketCount;
    private int mapPacketCount;

    public CrashGuardModule() {
        super("CrashGuard", "Protects against cosmetic floods, unsafe numeric packets, complex chat and hostile resource packs", Category.MISC);
        instance = this;
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        Packet<?> packet = event.getPacket();
        if (packet == null) return;

        String packetName = packet.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        if (isUiStatePacket(packetName) && !allowUiPacket(false)) { event.cancel(); return; }
        if (packetName.contains("mapitemdata") && !allowUiPacket(true)) { event.cancel(); return; }

        if (packet instanceof net.minecraft.network.protocol.BundlePacket bundle) {
            if (!CrashGuardNetworkBudget.allowBundle(((me.alpha432.oyvey.mixin.crashguard.CrashGuardBundlePacketAccessor) bundle).neptunia$getPackets())) event.cancel();
        } else if (packet instanceof ClientboundSoundPacket sound) {
            if (!safeSound(sound.getVolume(), sound.getPitch(), sound.getX(), sound.getY(), sound.getZ())
                    || !allowPacket(false)) event.cancel();
        } else if (packet instanceof ClientboundSoundEntityPacket sound) {
            if (!safeSound(sound.getVolume(), sound.getPitch(), 0, 0, 0)
                    || !allowPacket(false)) event.cancel();
        } else if (packet instanceof ClientboundExplodePacket explosion) {
            if (!safeExplosion(explosion)) event.cancel();
        } else {
            String packetName = packet.getClass().getSimpleName();
            if (packetName.contains("Particle") && !allowPacket(true)) event.cancel();
        }
    }

    private static boolean isUiStatePacket(String name) {
        return name.contains("title") || name.contains("subtitle") || name.contains("actionbar")
                || name.contains("boss") || name.contains("scoreboard") || name.contains("objective")
                || name.contains("team") || name.contains("advancement") || name.contains("recipe");
    }

    private synchronized boolean allowUiPacket(boolean map) {
        long now = System.nanoTime();
        if (uiWindowStart == 0L || now - uiWindowStart >= WINDOW_NANOS || now < uiWindowStart) {
            uiWindowStart = now;
            uiPacketCount = mapPacketCount = 0;
        }
        if (map) {
            if (mapPacketCount >= mapPackets.getValue()) return false;
            mapPacketCount++;
        } else {
            if (uiPacketCount >= uiPackets.getValue()) return false;
            uiPacketCount++;
        }
        return true;
    }

    private static boolean safeSound(float volume, float pitch, double x, double y, double z) {
        return Float.isFinite(volume) && Float.isFinite(pitch)
                && Math.abs(volume) <= 1024.0F && Math.abs(pitch) <= 64.0F
                && safeVector(x, y, z, 30_000_000.0D);
    }

    private boolean safeExplosion(ClientboundExplodePacket packet) {
        Vec3 center = packet.center();
        if (center == null || !safeVector(center.x, center.y, center.z, 30_000_000.0D)
                || !Float.isFinite(packet.radius()) || Math.abs(packet.radius()) > 1_000_000.0F
                || packet.blockCount() < 0 || packet.blockCount() > maxExplosionBlocks.getValue()) return false;
        return packet.playerKnockback().map(v -> safeVector(v.x, v.y, v.z, 1_000_000.0D)).orElse(true);
    }

    private static boolean safeVector(double x, double y, double z, double max) {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                && Math.abs(x) <= max && Math.abs(y) <= max && Math.abs(z) <= max;
    }

    private synchronized boolean allowPacket(boolean particle) {
        long now = System.nanoTime();
        if (packetWindowStart == 0L || now - packetWindowStart >= WINDOW_NANOS || now < packetWindowStart) {
            packetWindowStart = now;
            particlePacketCount = soundPacketCount = 0;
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

    public static boolean allowParticleEffect() {
        CrashGuardModule guard = instance;
        return guard == null || !guard.isEnabled() || guard.allowParticleEffectInternal();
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

    public static boolean allowSound(SoundInstance sound) {
        CrashGuardModule guard = instance;
        if (guard == null || !guard.isEnabled() || sound == null) return true;
        try {
            return safeSound(sound.getVolume(), sound.getPitch(), sound.getX(), sound.getY(), sound.getZ())
                    && guard.allowPacket(false);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static boolean allowChatDisplay(Object component) {
        CrashGuardModule guard = instance;
        if (guard == null || !guard.isEnabled()) return true;
        if (component != null && !CrashGuardTextBudget.isSafe(component,
                guard.maxTextNodes.getValue(), guard.maxTextDepth.getValue(),
                guard.maxTextCharacters.getValue())) return false;
        synchronized (guard) {
            long now = System.nanoTime();
            if (guard.packetWindowStart == 0L || now - guard.packetWindowStart >= WINDOW_NANOS || now < guard.packetWindowStart) {
                guard.packetWindowStart = now;
                guard.chatCount = 0;
            }
            if (guard.chatCount >= guard.chatMessages.getValue()) return false;
            guard.chatCount++;
            return true;
        }
    }

    public static boolean allowExplosionEffect() {
        CrashGuardModule guard = instance;
        if (guard == null || !guard.isEnabled()) return true;
        synchronized (guard) {
            long now = System.nanoTime();
            if (guard.effectWindowStart == 0L || now - guard.effectWindowStart >= WINDOW_NANOS || now < guard.effectWindowStart) {
                guard.effectWindowStart = now;
                guard.explosionEffectCount = 0;
            }
            if (guard.explosionEffectCount >= guard.explosionEffects.getValue()) return false;
            guard.explosionEffectCount++;
            return true;
        }
    }

    public static boolean allowFireworkBurst() {
        return allowExplosionEffect();
    }

    public static boolean allowResourcePack(java.nio.file.Path path) {
        CrashGuardModule guard = instance;
        if (guard == null || !guard.isEnabled()) return true;
        return CrashGuardResourcePackPreflight.isSafe(path,
                guard.maxPackEntries.getValue(), (long) guard.maxPackMiB.getValue() * 1024L * 1024L);
    }

    @Override
    public void onDisable() {
        synchronized (this) {
            packetWindowStart = effectWindowStart = uiWindowStart = 0L;
            particlePacketCount = soundPacketCount = chatCount = explosionEffectCount = particleEffectCount = uiPacketCount = mapPacketCount = 0;
        }
    }
}
