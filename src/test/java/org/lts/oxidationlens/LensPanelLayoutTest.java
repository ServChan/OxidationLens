package org.lts.oxidationlens;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LensPanelLayoutTest {
    @Test void putsCompactPanelNextToCrosshairOnLargeScreen() {
        var panel = LensPanelLayout.place(480, 270, 132, 62);
        assertEquals(254, panel.x());
        assertEquals(104, panel.y());
    }

    @Test void movesWidePanelAboveCrosshairOnCompactScreen() {
        var panel = LensPanelLayout.place(320, 240, 245, 88);
        assertEquals(37, panel.x());
        assertTrue(panel.y() >= 6);
        assertTrue(panel.y() + panel.height() <= 106);
    }

    @Test void wrapsLongLinesByWidthBudgetAndNeverDrawsOutsideViewport() {
        for (int w = 160; w <= 1440; w++) {
            int width = LensPanelLayout.panelWidth(w, 1800);
            var panel = LensPanelLayout.place(w, 160, width, 96);
            assertNotNull(panel);
            assertTrue(panel.x() >= 6 && panel.x() + width <= w - 6);
            assertTrue(panel.y() >= 6 && panel.y() + panel.height() <= 154);
        }
        assertNull(LensPanelLayout.place(320, 90, 200, 89));
    }
}
