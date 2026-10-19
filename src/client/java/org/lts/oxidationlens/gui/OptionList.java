package org.lts.oxidationlens.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class OptionList extends ContainerObjectSelectionList<OptionList.Row> {
    public static final int CONTROL_HEIGHT = 20;
    public static final int SWITCH_WIDTH = 44;
    private static final int ROW_TOP = 24;
    private static final int LINE = 10;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFFA0A0A0;
    private static final int TEXT_DISABLED = 0xFF707070;
    private static final int HEADER = 0xFFFFFF55;
    private static final int RULE = 0x40FFFFFF;
    private static final int PANEL = 0x66000000;
    private static final int PANEL_EDGE = 0x33FFFFFF;

    private final Font font;
    private final int maxRowWidth;
    private final List<Runnable> refreshers = new ArrayList<>();
    private Runnable changed = this::refresh;

    public OptionList(Minecraft minecraft, int maxRowWidth) {
        super(minecraft, 0, 0, 0, ROW_TOP);
        this.font = minecraft.font;
        this.maxRowWidth = maxRowWidth;
    }

    public void place(int x, int y, int width, int height) {
        updateSizeAndPosition(width, height, x, y);
        boolean resized = false;
        for (Row row : children()) {
            int rowHeight = row.layout(getRowWidth());
            if (rowHeight != row.getHeight()) {
                row.setHeight(rowHeight);
                resized = true;
            }
        }
        if (resized) {
            updateSizeAndPosition(width, height, x, y);
        }
    }

    @Override
    public int getRowWidth() {
        return Math.max(160, Math.min(maxRowWidth, this.width - 24));
    }

    public void onChange(Runnable action) {
        this.changed = action;
    }

    public void refresh() {
        for (Runnable refresher : refreshers) {
            refresher.run();
        }
    }

    private void add(Row row) {
        addEntry(row, row.layout(getRowWidth()));
    }

    public void header(Component title, Component subtitle) {
        add(new HeaderRow(title, subtitle, !children().isEmpty()));
    }

    public void note(Component text) {
        add(new NoteRow(() -> text));
    }

    public void note(Supplier<Component> text) {
        add(new NoteRow(text));
    }

    public void panel(Supplier<List<Component>> lines, int lineCount) {
        add(new PanelRow(lines, lineCount));
    }

    public CycleButton<Boolean> toggle(Component label, Component description, BooleanSupplier value, Consumer<Boolean> change,
                                       BooleanSupplier active) {
        CycleButton<Boolean> button = CycleButton.onOffBuilder(value.getAsBoolean())
                .displayOnlyValue()
                .withCustomNarration(cycle -> narration(label, cycle.createDefaultNarrationMessage(), description))
                .create(0, 0, SWITCH_WIDTH, CONTROL_HEIGHT, label, (cycle, state) -> {
                    change.accept(state);
                    changed.run();
                });
        refreshers.add(() -> {
            button.setValue(value.getAsBoolean());
            button.active = active == null || active.getAsBoolean();
        });
        add(new OptionRow(label, description, button));
        return button;
    }

    public <T> CycleButton<T> cycle(Component label, Component description, List<T> values, Function<T, Component> names,
                                    Supplier<T> value, Consumer<T> change, BooleanSupplier active) {
        int widest = 0;
        for (T candidate : values) {
            widest = Math.max(widest, font.width(names.apply(candidate)));
        }
        CycleButton<T> button = CycleButton.builder(names, value.get())
                .withValues(values)
                .displayOnlyValue()
                .withCustomNarration(cycle -> narration(label, cycle.createDefaultNarrationMessage(), description))
                .create(0, 0, controlWidth(widest), CONTROL_HEIGHT, label, (cycle, state) -> {
                    change.accept(state);
                    changed.run();
                });
        refreshers.add(() -> {
            button.setValue(value.get());
            button.active = active == null || active.getAsBoolean();
        });
        add(new OptionRow(label, description, button));
        return button;
    }

    public Button action(Component label, Component description, List<Component> possibleValues, Supplier<Component> value,
                         Runnable press, BooleanSupplier active) {
        int widest = font.width(value.get());
        for (Component candidate : possibleValues) {
            widest = Math.max(widest, font.width(candidate));
        }
        Button button = Button.builder(value.get(), pressed -> {
                    press.run();
                    changed.run();
                })
                .bounds(0, 0, controlWidth(widest), CONTROL_HEIGHT)
                .createNarration(message -> narration(label, message.get(), description))
                .build();
        refreshers.add(() -> {
            button.setMessage(value.get());
            button.active = active == null || active.getAsBoolean();
        });
        add(new OptionRow(label, description, button));
        return button;
    }

    private static int controlWidth(int textWidth) {
        return Math.min(150, Math.max(SWITCH_WIDTH + 16, textWidth + 20));
    }

    private static MutableComponent narration(Component label, Component state, Component description) {
        return description == null
                ? CommonComponents.joinForNarration(label, state)
                : CommonComponents.joinForNarration(label, state, description);
    }

    public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
        protected List<AbstractWidget> widgets() {
            return List.of();
        }

        abstract int layout(int width);

        @Override
        public List<? extends GuiEventListener> children() {
            return widgets();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return widgets();
        }
    }

    private final class HeaderRow extends Row {
        private final Component title;
        private final Component subtitle;
        private final int gapAbove;
        private List<FormattedCharSequence> subtitleLines = List.of();

        HeaderRow(Component title, Component subtitle, boolean gapAbove) {
            this.title = title;
            this.subtitle = subtitle;
            this.gapAbove = gapAbove ? 10 : 2;
        }

        @Override
        int layout(int width) {
            subtitleLines = subtitle == null ? List.of() : font.split(subtitle, Math.max(40, width - 4));
            return gapAbove + 16 + subtitleLines.size() * LINE + (subtitleLines.isEmpty() ? 0 : 4);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            int x = getContentX();
            int y = getContentY() + gapAbove;
            graphics.text(font, title, x, y, HEADER, true);
            int ruleStart = x + font.width(title) + 6;
            if (ruleStart < getContentRight()) {
                graphics.fill(ruleStart, y + 4, getContentRight(), y + 5, RULE);
            }
            for (int i = 0; i < subtitleLines.size(); i++) {
                graphics.text(font, subtitleLines.get(i), x, y + 14 + i * LINE, TEXT_DIM, false);
            }
        }
    }

    private final class NoteRow extends Row {
        private final Supplier<Component> text;
        private Component laidOut;
        private int wrapWidth;
        private List<FormattedCharSequence> lines = List.of();

        NoteRow(Supplier<Component> text) {
            this.text = text;
        }

        @Override
        int layout(int width) {
            wrapWidth = Math.max(40, width - 4);
            laidOut = text.get();
            lines = font.split(laidOut, wrapWidth);
            return Math.max(1, lines.size()) * LINE + 6;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            Component current = text.get();
            if (!current.equals(laidOut)) {
                laidOut = current;
                lines = font.split(current, wrapWidth);
            }
            int shown = Math.min(lines.size(), Math.max(1, (getHeight() - 6) / LINE));
            for (int i = 0; i < shown; i++) {
                graphics.text(font, lines.get(i), getContentX(), getContentY() + 1 + i * LINE, TEXT_DIM, false);
            }
        }
    }

    private final class PanelRow extends Row {
        private final Supplier<List<Component>> lines;
        private final int lineCount;

        PanelRow(Supplier<List<Component>> lines, int lineCount) {
            this.lines = lines;
            this.lineCount = lineCount;
        }

        @Override
        int layout(int width) {
            return lineCount * (LINE + 1) + 14;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            int left = getContentX();
            int top = getContentY();
            int right = getContentRight();
            int bottom = top + getHeight() - 4;
            graphics.fill(left, top, right, bottom, PANEL);
            graphics.fill(left, top, right, top + 1, PANEL_EDGE);
            graphics.fill(left, bottom - 1, right, bottom, PANEL_EDGE);
            List<Component> current = lines.get();
            int room = right - left - 12;
            for (int i = 0; i < Math.min(lineCount, current.size()); i++) {
                Component line = current.get(i);
                String full = line.getString();
                if (font.width(line) <= room) {
                    graphics.text(font, line, left + 6, top + 5 + i * (LINE + 1), TEXT, false);
                } else {
                    String shown = font.plainSubstrByWidth(full, Math.max(0, room - font.width("..."))) + "...";
                    graphics.text(font, shown, left + 6, top + 5 + i * (LINE + 1), TEXT, false);
                }
            }
        }
    }

    private final class OptionRow extends Row {
        private static final int GAP = 6;
        private final Component label;
        private final Component description;
        private final AbstractWidget control;
        private List<FormattedCharSequence> descriptionLines = List.of();

        OptionRow(Component label, Component description, AbstractWidget control) {
            this.label = label;
            this.description = description;
            this.control = control;
        }

        @Override
        protected List<AbstractWidget> widgets() {
            return List.of(control);
        }

        @Override
        int layout(int width) {
            descriptionLines = description == null ? List.of() : font.split(description, Math.max(40, width - 4));
            return ROW_TOP + (descriptionLines.isEmpty() ? 0 : descriptionLines.size() * LINE + 4);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            int x = getContentX();
            int y = getContentY();
            control.setPosition(getContentRight() - control.getWidth(), y);
            control.extractRenderState(graphics, mouseX, mouseY, a);

            int room = getContentRight() - control.getWidth() - GAP - x;
            String full = label.getString();
            boolean clipped = font.width(label) > room;
            boolean active = control.active;
            if (clipped) {
                String shown = font.plainSubstrByWidth(full, Math.max(0, room - font.width("..."))) + "...";
                graphics.text(font, shown, x, y + 6, active ? TEXT : TEXT_DISABLED, true);
            } else {
                graphics.text(font, label, x, y + 6, active ? TEXT : TEXT_DISABLED, true);
            }
            for (int i = 0; i < descriptionLines.size(); i++) {
                graphics.text(font, descriptionLines.get(i), x, y + ROW_TOP + i * LINE, active ? TEXT_DIM : TEXT_DISABLED, false);
            }
            boolean overLabel = mouseX >= x && mouseX < x + room && mouseY >= y + 4 && mouseY < y + 16;
            if (clipped && overLabel) {
                graphics.setTooltipForNextFrame(font, label, mouseX, mouseY);
            }
        }
    }
}
