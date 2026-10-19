package org.lts.oxidationlens;

public final class OxidationOdds {
    public static final int SCAN_DISTANCE = 4;
    public static final float RANDOM_TICK_ROLL = 0.05688889F;
    public static final int SECTION_VOLUME = 16 * 16 * 16;
    public static final int DEFAULT_RANDOM_TICK_SPEED = 3;

    private OxidationOdds() {
    }

    public static Forecast forecast(int ownStage, int[] neighbourStages, float chanceModifier, int randomTickSpeed) {
        int higher = 0;
        int same = 0;
        for (int stage : neighbourStages) {
            if (stage < ownStage) {
                return Forecast.BLOCKED;
            }
            if (stage > ownStage) {
                higher++;
            } else {
                same++;
            }
        }
        float share = (higher + 1) / (float) (higher + same + 1);
        float chancePerRandomTick = RANDOM_TICK_ROLL * share * share * chanceModifier;
        double expectedTicks = expectedTicks(chancePerRandomTick, randomTickSpeed);
        return new Forecast(false, chancePerRandomTick, higher, same, expectedTicks);
    }

    public static double expectedTicks(float chancePerRandomTick, int randomTickSpeed) {
        if (chancePerRandomTick <= 0.0F || randomTickSpeed <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        double perGameTick = (double) randomTickSpeed / SECTION_VOLUME * chancePerRandomTick;
        return 1.0 / perGameTick;
    }

    public static void forEachOffset(OffsetConsumer consumer) {
        for (int dx = -SCAN_DISTANCE; dx <= SCAN_DISTANCE; dx++) {
            int restX = SCAN_DISTANCE - Math.abs(dx);
            for (int dy = -restX; dy <= restX; dy++) {
                int restY = restX - Math.abs(dy);
                for (int dz = -restY; dz <= restY; dz++) {
                    if (dx != 0 || dy != 0 || dz != 0) {
                        consumer.accept(dx, dy, dz);
                    }
                }
            }
        }
    }

    public static int offsetCount() {
        int[] count = new int[1];
        forEachOffset((dx, dy, dz) -> count[0]++);
        return count[0];
    }

    @FunctionalInterface
    public interface OffsetConsumer {
        void accept(int dx, int dy, int dz);
    }

    public record Forecast(boolean blocked, float chancePerRandomTick, int moreOxidized, int sameStage,
                           double expectedTicks) {
        public static final Forecast BLOCKED = new Forecast(true, 0.0F, 0, 0, Double.POSITIVE_INFINITY);
    }
}
