package me.alpha432.oyvey.mixin.crashguard;

import io.netty.buffer.ByteBuf;
import me.alpha432.oyvey.features.modules.misc.CrashGuardNetworkBudget;
import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Rejects oversized or pathological inflate requests before decompression allocation. */
@Mixin(CompressionDecoder.class)
public abstract class CrashGuardCompressionMixin {
    @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
    private void neptunia$guardCompressedFrame(io.netty.channel.ChannelHandlerContext context,
            ByteBuf input, List<Object> output, CallbackInfo ci) {
        long header = peekVarInt(input);
        if (header == Long.MIN_VALUE) return;
        int headerBytes = (int) (header >>> 32);
        int declaredBytes = (int) header;
        int compressedBytes = input.readableBytes() - headerBytes;
        if (!CrashGuardNetworkBudget.allowCompressedFrame(compressedBytes, declaredBytes)) {
            input.skipBytes(input.readableBytes());
            ci.cancel();
        }
    }

    private static long peekVarInt(ByteBuf input) {
        int result = 0;
        int shift = 0;
        int index = input.readerIndex();
        int start = index;
        while (index < input.writerIndex() && shift < 35) {
            int value = input.getUnsignedByte(index++);
            result |= (value & 0x7F) << shift;
            if ((value & 0x80) == 0) return ((long) (index - start) << 32) | (result & 0xFFFFFFFFL);
            shift += 7;
        }
        return Long.MIN_VALUE;
    }
}
