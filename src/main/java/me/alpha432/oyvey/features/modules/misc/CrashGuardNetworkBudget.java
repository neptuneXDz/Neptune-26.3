package me.alpha432.oyvey.features.modules.misc;

import net.minecraft.network.protocol.Packet;

/** Small, allocation-bounded network work limits for packet containers and compressed frames. */
public final class CrashGuardNetworkBudget {
    private static final int MAX_BUNDLE_PACKETS = 256;
    private static final int MAX_COMPRESSED_BYTES = 2 * 1024 * 1024;
    private static final int MAX_UNCOMPRESSED_BYTES = 8 * 1024 * 1024;
    private static final int MAX_COMPRESSION_RATIO = 128;

    private CrashGuardNetworkBudget() {}

    public static boolean allowBundle(Iterable<? extends Packet<?>> packets) {
        if (packets == null) return false;
        int count = 0;
        try {
            for (Packet<?> ignored : packets) {
                if (++count > MAX_BUNDLE_PACKETS) return false;
            }
            return true;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static boolean allowCompressedFrame(int compressedBytes, int declaredBytes) {
        if (compressedBytes < 0 || declaredBytes < 0) return false;
        if (compressedBytes > MAX_COMPRESSED_BYTES || declaredBytes > MAX_UNCOMPRESSED_BYTES) return false;
        if (declaredBytes == 0) return compressedBytes <= MAX_COMPRESSED_BYTES;
        return compressedBytes > 0 && (long) declaredBytes <= (long) compressedBytes * MAX_COMPRESSION_RATIO;
    }

    public static int capEmbeddedProjectiles(int reported) {
        return Math.max(0, Math.min(reported, 32));
    }
}
