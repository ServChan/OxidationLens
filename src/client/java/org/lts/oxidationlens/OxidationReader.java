package org.lts.oxidationlens;

import java.util.Arrays;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

public final class OxidationReader {
    private OxidationReader() {
    }

    public static OxidationInfo read(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof ChangeOverTimeBlock<?> ageing) {
            return info(ageing, false);
        }
        Block unwaxed = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(block);
        if (unwaxed instanceof ChangeOverTimeBlock<?> ageing) {
            return info(ageing, true);
        }
        return null;
    }

    private static OxidationInfo info(ChangeOverTimeBlock<?> block, boolean waxed) {
        Enum<?> age = block.getAge();
        Enum<?>[] stages = age.getDeclaringClass().getEnumConstants();
        return new OxidationInfo(age, stages, waxed, block.getChanceModifier());
    }

    public static OxidationOdds.Forecast forecast(Level level, BlockPos pos, OxidationInfo info, int randomTickSpeed) {
        if (info.waxed() || info.isLast()) {
            return null;
        }
        Class<?> type = info.age().getDeclaringClass();
        int[] buffer = new int[OxidationOdds.offsetCount()];
        int[] size = new int[1];
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        OxidationOdds.forEachOffset((dx, dy, dz) -> {
            cursor.setWithOffset(pos, dx, dy, dz);
            if (level.getBlockState(cursor).getBlock() instanceof ChangeOverTimeBlock<?> neighbour
                    && neighbour.getAge().getDeclaringClass() == type) {
                buffer[size[0]++] = neighbour.getAge().ordinal();
            }
        });
        int[] stages = Arrays.copyOf(buffer, size[0]);
        return OxidationOdds.forecast(info.stage(), stages, info.chanceModifier(), randomTickSpeed);
    }

    public static Component stageName(Enum<?> age) {
        if (age instanceof WeatheringCopper.WeatherState weather) {
            return Component.translatable("oxidationlens.stage." + weather.getSerializedName());
        }
        String raw = age.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Component.literal(Character.toUpperCase(raw.charAt(0)) + raw.substring(1));
    }

    public record OxidationInfo(Enum<?> age, Enum<?>[] stages, boolean waxed, float chanceModifier) {
        public int stage() {
            return age.ordinal();
        }

        public int stageCount() {
            return stages.length;
        }

        public boolean isLast() {
            return age.ordinal() >= stages.length - 1;
        }

        public Enum<?> next() {
            return isLast() ? null : stages[age.ordinal() + 1];
        }
    }
}
