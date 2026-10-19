package org.lts.oxidationlens;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OxidationOddsTest {
    @Test
    void loneUnaffectedBlockUsesTheReducedModifier() {
        OxidationOdds.Forecast forecast = OxidationOdds.forecast(0, new int[0], 0.75F, 3);
        assertFalse(forecast.blocked());
        assertEquals(0.05688889F * 0.75F, forecast.chancePerRandomTick(), 1.0e-7F);
        assertEquals(1600.0, forecast.expectedTicks() / 20.0, 1.0);
    }

    @Test
    void lessOxidizedNeighbourBlocksOxidation() {
        OxidationOdds.Forecast forecast = OxidationOdds.forecast(2, new int[]{3, 2, 1}, 1.0F, 3);
        assertTrue(forecast.blocked());
        assertTrue(Double.isInfinite(forecast.expectedTicks()));
    }

    @Test
    void sameStageNeighboursSlowItDown() {
        OxidationOdds.Forecast alone = OxidationOdds.forecast(1, new int[0], 1.0F, 3);
        OxidationOdds.Forecast crowded = OxidationOdds.forecast(1, new int[]{1, 1, 1}, 1.0F, 3);
        assertEquals(alone.chancePerRandomTick() / 16.0F, crowded.chancePerRandomTick(), 1.0e-7F);
        assertEquals(3, crowded.sameStage());
    }

    @Test
    void moreOxidizedNeighboursCountAsHelp() {
        OxidationOdds.Forecast forecast = OxidationOdds.forecast(1, new int[]{2, 3, 1}, 1.0F, 3);
        assertEquals(2, forecast.moreOxidized());
        float share = 3.0F / 4.0F;
        assertEquals(0.05688889F * share * share, forecast.chancePerRandomTick(), 1.0e-7F);
    }

    @Test
    void zeroRandomTickSpeedNeverAges() {
        assertTrue(Double.isInfinite(OxidationOdds.expectedTicks(0.05F, 0)));
    }

    @Test
    void neighbourScanMatchesTheManhattanDiamond() {
        Set<String> seen = new HashSet<>();
        OxidationOdds.forEachOffset((dx, dy, dz) -> {
            assertTrue(Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= OxidationOdds.SCAN_DISTANCE);
            assertTrue(seen.add(dx + "," + dy + "," + dz));
        });
        assertFalse(seen.contains("0,0,0"));
        assertEquals(128, seen.size());
        assertEquals(128, OxidationOdds.offsetCount());
    }
}
