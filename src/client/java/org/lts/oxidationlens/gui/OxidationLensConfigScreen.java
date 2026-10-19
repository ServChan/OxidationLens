package org.lts.oxidationlens.gui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lts.oxidationlens.OxidationLensClient;
import org.lts.oxidationlens.OxidationLensConfig;

public final class OxidationLensConfigScreen extends Screen {
    private static final int HEADER = 33;
    private static final int FOOTER = 33;
    private static final List<Integer> DISTANCES = List.of(4, 8, 16, 24, 32, 48, 64);
    private static final List<Integer> RADII = List.of(2, 3, 4, 6, 8, 10, 12, 16);
    private static final List<Integer> LIMITS = List.of(16, 32, 64, 128, 256);

    private final Screen parent;
    private final OxidationLensConfig config;
    private OptionList list;
    private boolean saveFailed;

    public OxidationLensConfigScreen(Screen parent) {
        super(Component.translatable("oxidationlens.screen.title"));
        this.parent = parent;
        this.config = OxidationLensConfig.currentCopy();
    }

    @Override
    protected void init() {
        list = new OptionList(this.minecraft, 310);
        list.place(0, HEADER, this.width, this.height - HEADER - FOOTER);

        list.header(Component.translatable("oxidationlens.section.key"), null);
        list.note(() -> Component.translatable("oxidationlens.option.key.note",
                OxidationLensClient.SHOW_KEY.getTranslatedKeyMessage()));
        list.cycle(Component.translatable("oxidationlens.option.mode"),
                null,
                List.of(true, false),
                value -> Component.translatable(value ? "oxidationlens.mode.hold" : "oxidationlens.mode.toggle"),
                () -> config.holdToShow, value -> config.holdToShow = value, null);
        list.action(Component.translatable("oxidationlens.option.rebind"),
                null,
                List.of(),
                () -> Component.translatable("oxidationlens.button.controls"),
                () -> this.minecraft.gui.setScreen(new KeyBindsScreen(this, this.minecraft.options)),
                null);

        list.header(Component.translatable("oxidationlens.section.panel"), null);
        list.cycle(Component.translatable("oxidationlens.option.distance"),
                Component.translatable("oxidationlens.option.distance.hint"),
                DISTANCES, OxidationLensConfigScreen::blocks,
                () -> nearest(DISTANCES, config.lookDistance), value -> config.lookDistance = value, null);
        list.toggle(Component.translatable("oxidationlens.option.forecast"),
                Component.translatable("oxidationlens.option.forecast.hint"),
                () -> config.showForecast, value -> config.showForecast = value, null);
        list.toggle(Component.translatable("oxidationlens.option.tool_hint"), null,
                () -> config.showToolHint, value -> config.showToolHint = value, null);

        list.header(Component.translatable("oxidationlens.section.nearby"), null);
        list.toggle(Component.translatable("oxidationlens.option.nearby"),
                Component.translatable("oxidationlens.option.nearby.hint"),
                () -> config.showNearby, value -> config.showNearby = value, null);
        list.cycle(Component.translatable("oxidationlens.option.radius"), null,
                RADII, OxidationLensConfigScreen::blocks,
                () -> nearest(RADII, config.nearbyRadius), value -> config.nearbyRadius = value,
                () -> config.showNearby);
        list.cycle(Component.translatable("oxidationlens.option.limit"), null,
                LIMITS, value -> Component.literal(Integer.toString(value)),
                () -> nearest(LIMITS, config.nearbyLimit), value -> config.nearbyLimit = value,
                () -> config.showNearby);
        list.toggle(Component.translatable("oxidationlens.option.walls"),
                Component.translatable("oxidationlens.option.walls.hint"),
                () -> config.nearbyThroughWalls, value -> config.nearbyThroughWalls = value,
                () -> config.showNearby);
        list.refresh();
        addRenderableWidget(list);

        addRenderableWidget(Button.builder(Component.translatable("oxidationlens.button.save"), button -> saveAndClose())
                .bounds(this.width / 2 - 155, this.height - 27, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(this.width / 2 + 5, this.height - 27, 150, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
        super.extractRenderState(graphics, mouseX, mouseY, tickDelta);
        boolean inWorld = this.minecraft.level != null;
        graphics.blit(RenderPipelines.GUI_TEXTURED, inWorld ? Screen.INWORLD_HEADER_SEPARATOR : Screen.HEADER_SEPARATOR,
                0, HEADER - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, inWorld ? Screen.INWORLD_FOOTER_SEPARATOR : Screen.FOOTER_SEPARATOR,
                0, this.height - FOOTER, 0.0F, 0.0F, this.width, 2, 32, 2);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
        if (saveFailed) {
            graphics.centeredText(this.font, Component.translatable("oxidationlens.error.save"),
                    this.width / 2, this.height - FOOTER - 12, 0xFFFF5555);
        }
    }

    private void saveAndClose() {
        if (OxidationLensConfig.save(config)) {
            onClose();
        } else {
            saveFailed = true;
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    private static Component blocks(int value) {
        return Component.translatable("oxidationlens.value.blocks", value);
    }

    private static int nearest(List<Integer> values, int current) {
        int best = values.getFirst();
        for (int value : values) {
            if (Math.abs(value - current) < Math.abs(best - current)) {
                best = value;
            }
        }
        return best;
    }
}
