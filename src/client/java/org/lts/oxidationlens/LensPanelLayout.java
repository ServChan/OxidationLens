package org.lts.oxidationlens;

record LensPanelLayout(int x, int y, int width, int height) {
    static final int MARGIN = 6;
    static final int RETICLE_GAP = 14;
    static final int MAX_WIDTH = 264;
    private static final int HOTBAR_GAP = 26;

    static int panelWidth(int displayWidth, int naturalWidth) {
        return Math.min(naturalWidth, Math.min(MAX_WIDTH, displayWidth - MARGIN * 2));
    }

    static LensPanelLayout place(int screenW, int screenH, int width, int height) {
        if (width <= 0 || height <= 0 || width > screenW - MARGIN * 2 || height > screenH - MARGIN * 2) {
            return null;
        }
        int cx = screenW / 2;
        int cy = screenH / 2;
        int centeredY = Math.clamp(cy - height / 2, MARGIN, screenH - MARGIN - height);
        if (cx + RETICLE_GAP + width <= screenW - MARGIN) {
            return new LensPanelLayout(cx + RETICLE_GAP, centeredY, width, height);
        }
        if (cx - RETICLE_GAP - width >= MARGIN) {
            return new LensPanelLayout(cx - RETICLE_GAP - width, centeredY, width, height);
        }
        int x = (screenW - width) / 2;
        int above = cy - RETICLE_GAP - height;
        if (above >= MARGIN) {
            return new LensPanelLayout(x, above, width, height);
        }
        int below = cy + RETICLE_GAP;
        if (below + height <= screenH - HOTBAR_GAP) {
            return new LensPanelLayout(x, below, width, height);
        }
        return new LensPanelLayout(x, MARGIN, width, height);
    }
}
