package org.lts.oxidationlens;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class OxidationLensState {
    private static final OxidationLensState INSTANCE = new OxidationLensState();
    private static final int NEARBY_REFRESH_TICKS = 4;
    private static final int RULE_REFRESH_TICKS = 40;

    private volatile Snapshot snapshot = Snapshot.EMPTY;
    private boolean toggled;
    private int nearbyCooldown;
    private int ruleCooldown;
    private int randomTickSpeed = OxidationOdds.DEFAULT_RANDOM_TICK_SPEED;
    private boolean randomTickSpeedKnown;
    private List<Label> nearby = List.of();

    private OxidationLensState() {
    }

    public static OxidationLensState getInstance() {
        return INSTANCE;
    }

    public Snapshot snapshot() {
        return snapshot;
    }

    public void tick(Minecraft minecraft) {
        OxidationLensConfig config = OxidationLensConfig.current();
        boolean active = readKey(minecraft, config);
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (!active || player == null || level == null) {
            if (snapshot != Snapshot.EMPTY) {
                snapshot = Snapshot.EMPTY;
                nearby = List.of();
                nearbyCooldown = 0;
            }
            return;
        }
        refreshRandomTickSpeed(minecraft);

        Target target = target(minecraft, player, level, config);
        if (config.showNearby) {
            if (--nearbyCooldown <= 0) {
                nearbyCooldown = NEARBY_REFRESH_TICKS;
                nearby = scanNearby(player, level, config, target == null ? null : target.pos());
            }
        } else {
            nearby = List.of();
        }
        snapshot = new Snapshot(true, target, nearby, randomTickSpeed, randomTickSpeedKnown);
    }

    private boolean readKey(Minecraft minecraft, OxidationLensConfig config) {
        if (config.holdToShow) {
            toggled = false;
            while (OxidationLensClient.SHOW_KEY.consumeClick()) {
            }
            return minecraft.gui.screen() == null && OxidationLensClient.SHOW_KEY.isDown();
        }
        while (OxidationLensClient.SHOW_KEY.consumeClick()) {
            toggled = !toggled;
        }
        return toggled;
    }

    private void refreshRandomTickSpeed(Minecraft minecraft) {
        if (--ruleCooldown > 0) {
            return;
        }
        ruleCooldown = RULE_REFRESH_TICKS;
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server == null) {
            randomTickSpeed = OxidationOdds.DEFAULT_RANDOM_TICK_SPEED;
            randomTickSpeedKnown = false;
            return;
        }
        try {
            randomTickSpeed = Math.max(0, server.getGameRules().get(GameRules.RANDOM_TICK_SPEED));
            randomTickSpeedKnown = true;
        } catch (RuntimeException exception) {
            OxidationLensClient.LOGGER.debug("Could not read the random tick speed", exception);
            randomTickSpeed = OxidationOdds.DEFAULT_RANDOM_TICK_SPEED;
            randomTickSpeedKnown = false;
        }
    }

    private Target target(Minecraft minecraft, LocalPlayer player, ClientLevel level, OxidationLensConfig config) {
        HitResult hit = player.pick(config.lookDistance, 1.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        BlockPos pos = blockHit.getBlockPos().immutable();
        BlockState state = level.getBlockState(pos);
        OxidationReader.OxidationInfo info = OxidationReader.read(state);
        OxidationOdds.Forecast forecast = info != null && config.showForecast
                ? OxidationReader.forecast(level, pos, info, randomTickSpeed)
                : null;
        return new Target(pos, state, info, forecast);
    }

    private static List<Label> scanNearby(LocalPlayer player, ClientLevel level, OxidationLensConfig config,
                                          BlockPos skip) {
        int radius = config.nearbyRadius;
        BlockPos origin = player.blockPosition();
        Vec3 eye = player.getEyePosition();
        List<Label> found = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    cursor.setWithOffset(origin, dx, dy, dz);
                    if (cursor.equals(skip)) {
                        continue;
                    }
                    OxidationReader.OxidationInfo info = OxidationReader.read(level.getBlockState(cursor));
                    if (info == null) {
                        continue;
                    }
                    BlockPos pos = cursor.immutable();
                    found.add(new Label(pos, info, eye.distanceToSqr(Vec3.atCenterOf(pos))));
                }
            }
        }
        found.sort(Comparator.comparingDouble(Label::distanceSqr));
        List<Label> shown = new ArrayList<>();
        for (Label label : found) {
            if (shown.size() >= config.nearbyLimit) {
                break;
            }
            if (config.nearbyThroughWalls || visible(player, level, eye, label.pos())) {
                shown.add(label);
            }
        }
        return List.copyOf(shown);
    }

    private static boolean visible(LocalPlayer player, ClientLevel level, Vec3 eye, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        BlockHitResult hit = level.clip(new ClipContext(eye, center, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(pos);
    }

    public record Target(BlockPos pos, BlockState state, OxidationReader.OxidationInfo info,
                         OxidationOdds.Forecast forecast) {
    }

    public record Label(BlockPos pos, OxidationReader.OxidationInfo info, double distanceSqr) {
    }

    public record Snapshot(boolean active, Target target, List<Label> nearby, int randomTickSpeed,
                           boolean randomTickSpeedKnown) {
        static final Snapshot EMPTY = new Snapshot(false, null, List.of(), OxidationOdds.DEFAULT_RANDOM_TICK_SPEED,
                false);
    }
}
