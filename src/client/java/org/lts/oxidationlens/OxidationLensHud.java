package org.lts.oxidationlens;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class OxidationLensHud {
    private static final int PANEL = 0xF51A1A1F;
    private static final int BORDER = 0xFF7A7A86;
    private static final int PAD = 7;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB0B0BC;
    private static final int GOLD = 0xFFF6C84F;
    private static final int YELLOW = 0xFFE8B356;
    private static final int LABEL_BACK = 0xA0000000;
    private static final int TRACK = 0xFF3A3A3A;
    private static final int[] COPPER = {0xFFE77C56, 0xFFAD8267, 0xFF6EA680, 0xFF4FAE96};
    private static final int LINE = 10;
    private static final int SEGMENT_WIDTH = 14;
    private static final int SEGMENT_GAP = 2;

    private OxidationLensHud() {
    }

    public static void render(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        if (minecraft.player == null || minecraft.level == null || minecraft.gui.hud.isHidden()) {
            return;
        }
        if (minecraft.gui.screen() != null) {
            return;
        }
        OxidationLensState.Snapshot snapshot = OxidationLensState.getInstance().snapshot();
        if (!snapshot.active()) {
            return;
        }
        Font font = minecraft.font;
        if (!snapshot.nearby().isEmpty()) {
            drawLabels(minecraft, graphics, font, snapshot.nearby());
        }
        if (snapshot.target() != null) {
            drawPanel(graphics, font, snapshot);
        }
    }

    private static void drawLabels(Minecraft minecraft, GuiGraphicsExtractor graphics, Font font,
                                   List<OxidationLensState.Label> labels) {
        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 cameraPos = camera.position();
        Matrix4f viewProjection = camera.getViewRotationProjectionMatrix(new Matrix4f());
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        Vector4f clip = new Vector4f();
        for (int i = labels.size() - 1; i >= 0; i--) {
            OxidationLensState.Label label = labels.get(i);
            clip.set((float) (label.pos().getX() + 0.5 - cameraPos.x), (float) (label.pos().getY() + 0.5 - cameraPos.y),
                    (float) (label.pos().getZ() + 0.5 - cameraPos.z), 1.0F).mul(viewProjection);
            if (clip.w <= 0.05F) {
                continue;
            }
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            if (Math.abs(ndcX) > 1.05F || Math.abs(ndcY) > 1.05F) {
                continue;
            }
            int x = Math.round((ndcX + 1.0F) * 0.5F * screenWidth);
            int y = Math.round((1.0F - ndcY) * 0.5F * screenHeight);
            Component text = shortLabel(label.info());
            int width = font.width(text);
            int left = x - width / 2 - 2;
            int top = y - 5;
            graphics.fill(left, top, left + width + 4, top + 11, LABEL_BACK);
            graphics.text(font, text, left + 2, top + 2, stageColor(label.info()), false);
        }
    }

    private static void drawPanel(GuiGraphicsExtractor graphics, Font font, OxidationLensState.Snapshot snapshot) {
        OxidationLensState.Target target = snapshot.target();
        OxidationLensConfig config = OxidationLensConfig.current();
        OxidationReader.OxidationInfo info = target.info();
        List<Line> lines = new ArrayList<>();
        Component title = target.state().getBlock().getName();
        if (info == null) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.not_oxidizing"), GRAY));
        } else {
            lines.add(new Line(Component.translatable("oxidationlens.panel.stage",
                    OxidationReader.stageName(info.age()), info.stage() + 1, info.stageCount()), WHITE));
            lines.add(null);
            if (info.waxed()) {
                lines.add(new Line(Component.translatable("oxidationlens.panel.waxed"), GOLD));
            } else {
                lines.add(new Line(Component.translatable("oxidationlens.panel.unwaxed"), GRAY));
            }
            addForecast(lines, info, target.forecast(), snapshot, config);
            if (config.showToolHint) {
                addToolHint(lines, info);
            }
        }

        int naturalWidth = font.width(title);
        for (Line line : lines) {
            naturalWidth = Math.max(naturalWidth, line == null ? barWidth(info) : font.width(line.text()));
        }
        ItemStack item = iconOf(target);
        int itemOffset = item.isEmpty() ? 0 : 21;
        int width = LensPanelLayout.panelWidth(graphics.guiWidth(), naturalWidth + PAD * 2 + itemOffset);
        int textWidth = width - PAD * 2 - itemOffset;
        if (textWidth < 16) return;
        List<FormattedCharSequence> titleLines = font.split(title, textWidth);
        List<PanelLine> rendered = new ArrayList<>();
        for (Line line : lines) {
            if (line == null) {
                if (barWidth(info) <= textWidth) rendered.add(null);
            } else {
                for (FormattedCharSequence part : font.split(line.text(), textWidth)) {
                    rendered.add(new PanelLine(part, line.color()));
                }
            }
        }
        int titleHeight = Math.max(item.isEmpty() ? LINE : 16, titleLines.size() * LINE) + 4;
        int height = PAD * 2 + titleHeight + rendered.size() * LINE;
        LensPanelLayout placement = LensPanelLayout.place(graphics.guiWidth(), graphics.guiHeight(), width, height);
        if (placement == null) return;

        int x = placement.x();
        int y = placement.y();
        graphics.fill(x, y, x + width, y + height, BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PANEL);
        if (!item.isEmpty()) graphics.item(item, x + PAD, y + PAD);
        int textX = x + PAD + itemOffset;
        int lineY = y + PAD;
        for (FormattedCharSequence part : titleLines) {
            graphics.text(font, part, textX, lineY, WHITE, true);
            lineY += LINE;
        }
        lineY = y + PAD + titleHeight;
        for (PanelLine line : rendered) {
            if (line == null) {
                drawBar(graphics, info, textX, lineY + 2);
            } else {
                graphics.text(font, line.text(), textX, lineY, line.color(), true);
            }
            lineY += LINE;
        }
    }

    private static void addForecast(List<Line> lines, OxidationReader.OxidationInfo info,
                                    OxidationOdds.Forecast forecast, OxidationLensState.Snapshot snapshot,
                                    OxidationLensConfig config) {
        if (info.isLast()) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.final"), GRAY));
            return;
        }
        if (info.waxed()) {
            return;
        }
        Component next = OxidationReader.stageName(info.next());
        if (!config.showForecast || forecast == null) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.next", next), GRAY));
            return;
        }
        if (forecast.blocked()) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.blocked"), YELLOW));
            lines.add(new Line(Component.translatable("oxidationlens.panel.blocked_reason"), GRAY));
            return;
        }
        if (snapshot.randomTickSpeed() <= 0) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.no_random_ticks"), YELLOW));
            return;
        }
        lines.add(new Line(Component.translatable("oxidationlens.panel.next_in", next,
                duration(forecast.expectedTicks())), WHITE));
        Component chance = Component.literal(String.format(Locale.ROOT, "%.2f%%",
                forecast.chancePerRandomTick() * 100.0F));
        lines.add(new Line(Component.translatable("oxidationlens.panel.chance", chance), GRAY));
        if (forecast.moreOxidized() > 0) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.faster", forecast.moreOxidized()), GRAY));
        }
        if (!snapshot.randomTickSpeedKnown()) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.assumed_speed",
                    OxidationOdds.DEFAULT_RANDOM_TICK_SPEED), GRAY));
        }
    }

    private static void addToolHint(List<Line> lines, OxidationReader.OxidationInfo info) {
        if (info.waxed()) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.axe_wax"), GRAY));
        } else if (info.stage() > 0) {
            lines.add(new Line(Component.translatable("oxidationlens.panel.axe_scrape"), GRAY));
        } else {
            lines.add(new Line(Component.translatable("oxidationlens.panel.honeycomb"), GRAY));
        }
    }

    static Component duration(double ticks) {
        if (!Double.isFinite(ticks)) {
            return Component.translatable("oxidationlens.time.never");
        }
        double seconds = ticks / 20.0;
        if (seconds < 90.0) {
            return Component.translatable("oxidationlens.time.seconds", Math.max(1, Math.round(seconds)));
        }
        double minutes = seconds / 60.0;
        if (minutes < 120.0) {
            return Component.translatable("oxidationlens.time.minutes", Math.round(minutes));
        }
        double hours = minutes / 60.0;
        if (hours < 48.0) {
            return Component.translatable("oxidationlens.time.hours", String.format(Locale.ROOT, "%.1f", hours));
        }
        return Component.translatable("oxidationlens.time.days", Math.round(hours / 24.0));
    }

    private static ItemStack iconOf(OxidationLensState.Target target) {
        return new ItemStack(target.state().getBlock().asItem());
    }

    private static int barWidth(OxidationReader.OxidationInfo info) {
        int count = info == null ? 0 : info.stageCount();
        return count * SEGMENT_WIDTH + Math.max(0, count - 1) * SEGMENT_GAP;
    }

    private static void drawBar(GuiGraphicsExtractor graphics, OxidationReader.OxidationInfo info, int x, int y) {
        for (int i = 0; i < info.stageCount(); i++) {
            int left = x + i * (SEGMENT_WIDTH + SEGMENT_GAP);
            int color = i <= info.stage() ? colorFor(i, info.stageCount()) : TRACK;
            graphics.fill(left, y, left + SEGMENT_WIDTH, y + 4, color);
            if (i == info.stage()) {
                graphics.fill(left, y + 5, left + SEGMENT_WIDTH, y + 6, WHITE);
            }
        }
    }

    private static Component shortLabel(OxidationReader.OxidationInfo info) {
        String key = info.waxed() ? "oxidationlens.label.waxed" : "oxidationlens.label";
        return Component.translatable(key, info.stage() + 1, info.stageCount());
    }

    private static int stageColor(OxidationReader.OxidationInfo info) {
        return colorFor(info.stage(), info.stageCount());
    }

    static int colorFor(int stage, int count) {
        if (count <= 1) {
            return COPPER[0];
        }
        int index = Math.round(stage * (COPPER.length - 1) / (float) (count - 1));
        return COPPER[Math.max(0, Math.min(COPPER.length - 1, index))];
    }

    private record PanelLine(FormattedCharSequence text, int color) {
    }

    private record Line(Component text, int color) {
    }
}
