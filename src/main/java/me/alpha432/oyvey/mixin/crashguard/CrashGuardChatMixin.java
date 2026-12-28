package me.alpha432.oyvey.mixin.crashguard;

import com.mojang.authlib.GameProfile;
import me.alpha432.oyvey.features.modules.misc.CrashGuardModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Limits rendered chat only, preserving signed-chat protocol bookkeeping. */
@Mixin(ChatListener.class)
public abstract class CrashGuardChatMixin {
    @Inject(method = "handlePlayerChatMessage", at = @At("HEAD"), cancellable = true)
    private void neptunia$guardPlayerChat(PlayerChatMessage message, GameProfile sender,
            ChatType.Bound bound, CallbackInfo ci) {
        Component display = message == null ? null : message.decoratedContent();
        if (!CrashGuardModule.allowChatDisplay(display)) {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null && message != null && message.signature() != null) {
                connection.markMessageAsProcessed(message.signature(), false);
            }
            ci.cancel();
        }
    }

    @Inject(method = "handleDisguisedChatMessage", at = @At("HEAD"), cancellable = true)
    private void neptunia$guardDisguisedChat(Component message, ChatType.Bound bound, CallbackInfo ci) {
        if (!CrashGuardModule.allowChatDisplay(message)) ci.cancel();
    }

    @Inject(method = "handleSystemMessage", at = @At("HEAD"), cancellable = true)
    private void neptunia$guardSystemChat(Component message, boolean overlay, CallbackInfo ci) {
        if (!CrashGuardModule.allowChatDisplay(message)) ci.cancel();
    }
}
