package me.alpha432.oyvey.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.event.impl.render.RenderBlockOutlineEvent;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.alpha432.oyvey.util.traits.Util.EVENT_BUS;
import static me.alpha432.oyvey.util.traits.Util.mc;

@Mixin(LevelRenderer.class)
public class MixinLevelRenderer {
    @Inject(method = "submitFeatures", at = @At("HEAD"))
    private void neptunia$submitFeatures(LevelRenderState levelRenderState, SubmitNodeCollector collector,
                                         boolean renderOutline, CallbackInfo ci) {
        var camera = mc.gameRenderer.mainCamera();
        PoseStack stack = new PoseStack();
        stack.pushPose();
        stack.mulPose(new Matrix4f()
                .rotation(com.mojang.math.Axis.XP.rotationDegrees(camera.xRot()))
                .rotate(com.mojang.math.Axis.YP.rotationDegrees(camera.yRot() + 180.0f)));
        stack.translate(-camera.position().x(), -camera.position().y(), -camera.position().z());
        EVENT_BUS.post(new Render3DEvent(stack, collector,
                mc.getDeltaTracker().getGameTimeDeltaPartialTick(true)));
        stack.popPose();
    }

    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
    private void neptunia$submitBlockOutline(PoseStack poseStack, SubmitNodeCollector collector,
                                             LevelRenderState levelRenderState, CallbackInfo ci) {
        if (EVENT_BUS.post(new RenderBlockOutlineEvent())) ci.cancel();
    }
}
