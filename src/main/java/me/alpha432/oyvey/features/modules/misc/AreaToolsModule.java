package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.event.system.Subscribe;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.Shapes;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * AreaTools port for Neptunia. The selected cuboid can be used for automatic
 * mining or for observing server block changes. Grief Detection reports the
 * changed block and does not claim to know which player caused the change.
 */
public final class AreaToolsModule extends Module {
    private final Setting<Mode> mode = mode("Mode", Mode.AutoDig);
    private final Setting<Boolean> selectArea = bool("SelectArea", true);
    private final Setting<Boolean> chatNotifications = bool("ChatNotifications", true);
    private final Setting<Integer> maxAreaBlocks = num("MaximumAreaBlocks", 8192, 1, 32768);
    private final Setting<Boolean> legitMode = bool("LegitMode", false);
    private final Setting<Integer> aimSpeed = num("AimSpeed", 8, 1, 30);
    private final Setting<Float> approachDistance = num("ApproachDistance", 3.8f, 2.5f, 5.0f);
    private final Setting<Boolean> skipBlockEntities = bool("SkipBlockEntities", true);
    private final Setting<Boolean> renderSelection = bool("RenderSelection", true);
    private final Setting<Color> sideColor = color("SideColor", 70, 160, 255, 35);
    private final Setting<Color> lineColor = color("LineColor", 70, 160, 255, 230);

    private BlockPos firstCorner;
    private BlockPos secondCorner;
    private final List<BlockPos> pendingBlocks = new ArrayList<>();
    private BlockPos activeTarget;
    private boolean areaTooLarge;
    private boolean previousUse;
    private boolean previousAttack;

    public AreaToolsModule() {
        super("AreaTools", "Selects an area for Auto Dig or block-change monitoring", Category.MISC);
    }

    @Override
    public void onEnable() {
        firstCorner = null;
        secondCorner = null;
        pendingBlocks.clear();
        activeTarget = null;
        areaTooLarge = false;
        previousUse = previousAttack = false;
        selectArea.setValue(true);
        message("Right-click the first corner, then left-click the second corner.");
    }

    @Override
    public void onDisable() {
        stopMovement();
        pendingBlocks.clear();
        activeTarget = null;
    }

    @Subscribe
    public void onMouseInput(MouseInputEvent event) {
        if (!selectArea.getValue() || mc.player == null || mc.hitResult == null
                || mc.hitResult.getType() != HitResult.Type.BLOCK
                || event.getAction() != com.mojang.blaze3d.platform.InputConstants.PRESS) return;

        if (event.getButton() == 1) {
            if (!(mc.hitResult instanceof BlockHitResult hit)) return;
            firstCorner = hit.getBlockPos().immutable();
            secondCorner = null;
            pendingBlocks.clear();
            activeTarget = null;
            event.cancel();
            message("First corner set at " + format(firstCorner) + ". Left-click the second corner.");
        } else if (event.getButton() == 0) {
            event.cancel();
            if (firstCorner == null) {
                message("Set the first corner first by right-clicking a block.");
                return;
            }
            if (!(mc.hitResult instanceof BlockHitResult hit)) return;
            secondCorner = hit.getBlockPos().immutable();
            selectArea.setValue(false);
            pendingBlocks.clear();
            activeTarget = null;
            areaTooLarge = false;
            message("Area selected: " + dimensions() + ". Mode: " + mode.getValue() + ".");
            if (mode.getValue() == Mode.AutoDig) prepareAutoDig();
            else message("Grief Detection is monitoring block changes in this area.");
        }
    }

    @Subscribe
    public void onBlockUpdate(PacketEvent.Receive event) {
        if (mode.getValue() != Mode.GriefDetection || !hasSelection()
                || !(event.getPacket() instanceof ClientboundBlockUpdatePacket packet)) return;

        BlockPos pos = packet.getPos();
        if (!inside(pos) || mc.level == null) return;
        BlockState oldState = mc.level.getBlockState(pos);
        BlockState newState = packet.getBlockState();
        if (oldState.isAir() && !newState.isAir()) {
            message("Detected placement of " + newState.getBlock().getName().getString()
                    + " at " + format(pos) + " (player unknown).");
        } else if (!oldState.isAir() && newState.isAir()) {
            message("Detected break of " + oldState.getBlock().getName().getString()
                    + " at " + format(pos) + " (player unknown).");
        }
    }

    @Override
    public void onTick() {
        if (nullCheck() || mode.getValue() != Mode.AutoDig || !hasSelection() || areaTooLarge) return;
        if (pendingBlocks.isEmpty()) {
            stopMovement();
            return;
        }

        if (activeTarget != null && !isEligible(activeTarget)) {
            pendingBlocks.remove(activeTarget);
            activeTarget = null;
        }

        if (activeTarget == null) activeTarget = findNearest();
        if (activeTarget == null) {
            pendingBlocks.removeIf(pos -> !isEligible(pos));
            stopMovement();
            return;
        }

        if (legitMode.getValue() && !inReach(activeTarget)) {
            walkTo(activeTarget);
            return;
        }

        stopMovement();
        if (legitMode.getValue()) aimAt(activeTarget);
        // Uses the normal client block-breaking path rather than changing world state locally.
        mc.gameMode.destroyBlock(activeTarget);
        if (mc.level.getBlockState(activeTarget).isAir()) {
            pendingBlocks.remove(activeTarget);
            activeTarget = null;
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (!renderSelection.getValue() || !hasSelection()) return;
        int minX = Math.min(firstCorner.getX(), secondCorner.getX());
        int minY = Math.min(firstCorner.getY(), secondCorner.getY());
        int minZ = Math.min(firstCorner.getZ(), secondCorner.getZ());
        int maxX = Math.max(firstCorner.getX(), secondCorner.getX()) + 1;
        int maxY = Math.max(firstCorner.getY(), secondCorner.getY()) + 1;
        int maxZ = Math.max(firstCorner.getZ(), secondCorner.getZ()) + 1;
        AABB box = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        event.getCollector().submitShapeOutline(event.getMatrix(), Shapes.create(box), Layers.lines(),
                lineColor.getValue().getRGB(), 1.5f, true);
    }

    private void prepareAutoDig() {
        pendingBlocks.clear();
        activeTarget = null;
        if (!hasSelection() || mc.level == null) return;
        int minX = Math.min(firstCorner.getX(), secondCorner.getX());
        int minY = Math.min(firstCorner.getY(), secondCorner.getY());
        int minZ = Math.min(firstCorner.getZ(), secondCorner.getZ());
        int maxX = Math.max(firstCorner.getX(), secondCorner.getX());
        int maxY = Math.max(firstCorner.getY(), secondCorner.getY());
        int maxZ = Math.max(firstCorner.getZ(), secondCorner.getZ());
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume > maxAreaBlocks.getValue()) {
            areaTooLarge = true;
            message("Area contains " + volume + " blocks; increase MaximumAreaBlocks or select a smaller area.");
            return;
        }
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) pendingBlocks.add(new BlockPos(x, y, z));
            }
        }
        message("Auto Dig queued " + pendingBlocks.size() + " positions.");
    }

    private BlockPos findNearest() {
        BlockPos nearest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : pendingBlocks) {
            if (!isEligible(pos)) continue;
            double distance = mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if ((legitMode.getValue() || distance <= 25.0) && distance < best) {
                best = distance;
                nearest = pos;
            }
        }
        return nearest;
    }

    private boolean isEligible(BlockPos pos) {
        if (mc.level == null || mc.player == null) return false;
        BlockState state = mc.level.getBlockState(pos);
        return !state.isAir() && (!skipBlockEntities.getValue() || mc.level.getBlockEntity(pos) == null)
                && mc.player.blockPosition().distToCenterSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 36.0;
    }

    private void walkTo(BlockPos pos) {
        double dx = pos.getX() + 0.5 - mc.player.getX();
        double dz = pos.getZ() + 0.5 - mc.player.getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        rotateToward(yaw, targetPitch(pos));
        mc.options.keyUp.setDown(true);
        mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);
        mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(false);
        mc.options.keyJump.setDown(mc.player.horizontalCollision);
    }

    private void aimAt(BlockPos pos) {
        double dx = pos.getX() + 0.5 - mc.player.getX();
        double dz = pos.getZ() + 0.5 - mc.player.getZ();
        rotateToward((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0), targetPitch(pos));
    }

    private float targetPitch(BlockPos pos) {
        double dx = pos.getX() + 0.5 - mc.player.getX();
        double dy = pos.getY() + 0.5 - mc.player.getEyeY();
        double dz = pos.getZ() + 0.5 - mc.player.getZ();
        return (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    }

    private void rotateToward(float yaw, float pitch) {
        float max = aimSpeed.getValue();
        float yawDelta = Mth.wrapDegrees(yaw - mc.player.getYRot());
        float pitchDelta = pitch - mc.player.getXRot();
        mc.player.setYRot(mc.player.getYRot() + Mth.clamp(yawDelta, -max, max));
        mc.player.setXRot(Mth.clamp(mc.player.getXRot() + Mth.clamp(pitchDelta, -max, max), -90.0f, 90.0f));
    }

    private boolean inReach(BlockPos pos) {
        return mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                <= approachDistance.getValue() * approachDistance.getValue();
    }

    private void stopMovement() {
        if (mc.options == null) return;
        mc.options.keyUp.setDown(false);
        mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);
        mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(false);
        mc.options.keyJump.setDown(false);
    }

    private boolean inside(BlockPos pos) {
        return pos.getX() >= Math.min(firstCorner.getX(), secondCorner.getX())
                && pos.getX() <= Math.max(firstCorner.getX(), secondCorner.getX())
                && pos.getY() >= Math.min(firstCorner.getY(), secondCorner.getY())
                && pos.getY() <= Math.max(firstCorner.getY(), secondCorner.getY())
                && pos.getZ() >= Math.min(firstCorner.getZ(), secondCorner.getZ())
                && pos.getZ() <= Math.max(firstCorner.getZ(), secondCorner.getZ());
    }

    private boolean hasSelection() { return firstCorner != null && secondCorner != null; }

    private String dimensions() {
        return (Math.abs(firstCorner.getX() - secondCorner.getX()) + 1) + " x "
                + (Math.abs(firstCorner.getY() - secondCorner.getY()) + 1) + " x "
                + (Math.abs(firstCorner.getZ() - secondCorner.getZ()) + 1);
    }

    private String format(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private void message(String text) {
        if (chatNotifications.getValue()) Command.sendMessage("[AreaTools] " + text);
    }

    private enum Mode { AutoDig, GriefDetection }
}
