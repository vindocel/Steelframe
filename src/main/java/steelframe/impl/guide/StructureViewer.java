package steelframe.impl.guide;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
*///?}
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideContext;
import steelframe.api.guide.GuideElement;
import steelframe.api.guide.GuideStructure;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Styles;
import steelframe.api.theme.Theme;
import steelframe.api.widget.WidgetState;
import steelframe.impl.paint.SteelframePaint;

/**
 * The 3D viewer of a guide structure and its parts list (from the Dimensional Flux Miner guide): drag to turn it,
 * one layer at a time, the loose parts or the formed machine; hovering a part in the list shows only that part.
 */
public final class StructureViewer {

    private static final int VIEW_HEIGHT = 130, BUTTON_H = 14;
    private static final int WINDOW = 0xFF343442, WINDOW_EDGE = 0xFF22232F, WINDOW_TEXT = 0xFFB5AEB8;

    /** How a structure is being viewed, kept while the game runs. */
    static final class View {
        float yaw = 35, pitch = 28;
        boolean autoRotate = true, formed;
        /** 0 = every layer, 1 = the bottom one, and so on. */
        int layer;
        @Nullable
        String highlight;
        long highlightTime, lastFrame;

        @Nullable
        String highlight() {
            return Util.getMillis() - highlightTime < 150 ? highlight : null;
        }
    }

    private static final Map<GuideStructure, View> VIEWS = new WeakHashMap<>();

    private StructureViewer() {
    }

    static View view(GuideStructure structure) {
        return VIEWS.computeIfAbsent(structure, key -> new View());
    }

    public static GuideElement viewer(GuideStructure structure) {
        return new Viewer(structure);
    }

    public static GuideElement partList(GuideStructure structure) {
        return new PartList(structure);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("steelframe.guide.viewer." + key, args);
    }

    /** The 3D view with its buttons: layer, parts or formed, auto rotation. */
    static final class Viewer implements GuideElement {
        private final GuideStructure structure;
        private boolean dragging;

        Viewer(GuideStructure structure) {
            this.structure = structure;
        }

        @Override
        public int height(GuideContext guide, int width) {
            return VIEW_HEIGHT;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            View view = view(structure);
            int viewH = VIEW_HEIGHT - BUTTON_H - 4;
            SteelframePaint.fill(g, x, y, x + width, y + viewH, WINDOW_EDGE);
            SteelframePaint.fill(g, x + 1, y + 1, x + width - 1, y + viewH - 1, WINDOW);
            long now = Util.getMillis();
            if (view.lastFrame != 0 && view.autoRotate && !dragging) {
                view.yaw = (view.yaw + (now - view.lastFrame) * 0.02F) % 360.0F;
            }
            view.lastFrame = now;
            if (!guide.turning()) {
                //? if >=26.1 {
                g.submitPictureInPictureRenderState(new StructureRenderer.State(structure, view.formed && structure.formed() != null,
                        view.layer, view.highlight(), view.yaw, view.pitch, x + 1, y + 9, x + width - 1, y + viewH - 1,
                        Math.min(width, viewH) / scaleDivisor(), g.peekScissorStack()));
                //?} else {
                /*StructureRenderer.render(Canvas.of(g, guide.font(), Theme.LIGHT), structure,
                        view.formed && structure.formed() != null, view.layer, view.highlight(), view.yaw, view.pitch,
                        x + 1, y + 9, x + width - 1, y + viewH - 1, Math.min(width, viewH) / scaleDivisor());
                *///?}
            }
            guide.fittedText(g, t("drag"), x + 4, y + 4, width - 8, WINDOW_TEXT, false);
            int by = y + viewH + 4, bw = (width - 8) / 3;
            boolean hasFormed = structure.formed() != null;
            button(guide, g, x, by, bw, layerLabel(view), mouseX, mouseY, !view.formed);
            button(guide, g, x + bw + 4, by, bw, t(view.formed ? "formed" : "parts"), mouseX, mouseY, hasFormed);
            button(guide, g, x + 2 * (bw + 4), by, width - 2 * (bw + 4), t(view.autoRotate ? "rotate_on" : "rotate_off"),
                    mouseX, mouseY, true);
        }

        /** Blocks per view: a larger structure is drawn smaller. */
        private float scaleDivisor() {
            int span = 1;
            for (GuideStructure.Block block : structure.blocks()) {
                span = Math.max(span, Math.max(Math.abs(block.x()), Math.max(Math.abs(block.y()), Math.abs(block.z()))) * 2 + 1);
            }
            return Math.max(4.6F, span * 1.55F);
        }

        //? if >=26.1 {
        private static void button(GuideContext guide, GuiGraphicsExtractor g, int x, int y, int w, Component label,
        //?} else {
        /*private static void button(GuideContext guide, GuiGraphics g, int x, int y, int w, Component label,
        *///?}
                                   int mouseX, int mouseY, boolean enabled) {
            boolean hover = enabled && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + BUTTON_H;
            Canvas c = Canvas.of(g, guide.font(), Theme.LIGHT).withStyle(Styles.STEELFRAME);
            Styles.STEELFRAME.button(c, x, y, w, BUTTON_H, new WidgetState(hover, false, false, false, !enabled));
            guide.fittedText(g, label, x + 3, y + (BUTTON_H - 8) / 2, w - 6, enabled ? 0xFFFFFFFF : 0xFFA0A0A0, true);
        }

        private Component layerLabel(View view) {
            return view.layer == 0 ? t("layer_all") : t("layer", view.layer);
        }

        @Override
        public boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
            View view = view(structure);
            int viewH = VIEW_HEIGHT - BUTTON_H - 4, by = y + viewH + 4, bw = (width - 8) / 3;
            int layers = structure.layers().size();
            if (mouseY >= by && mouseY < by + BUTTON_H) {
                if (mouseX >= x && mouseX < x + bw && !view.formed) {
                    view.layer = button == 1 ? (view.layer + layers) % (layers + 1) : (view.layer + 1) % (layers + 1);
                } else if (mouseX >= x + bw + 4 && mouseX < x + 2 * bw + 4 && structure.formed() != null) {
                    view.formed = !view.formed;
                } else if (mouseX >= x + 2 * (bw + 4) && mouseX < x + width) {
                    view.autoRotate = !view.autoRotate;
                } else {
                    return false;
                }
                guide.playClick();
                return true;
            }
            if (mouseY >= y && mouseY < y + viewH && mouseX >= x && mouseX < x + width) {
                dragging = true;
                return true;
            }
            return false;
        }

        @Override
        public boolean drag(GuideContext guide, double dragX, double dragY) {
            if (!dragging) return false;
            View view = view(structure);
            view.yaw = (float) ((view.yaw + dragX * 1.5) % 360.0);
            view.pitch = Mth.clamp((float) (view.pitch + dragY * 1.2), -10.0F, 85.0F);
            return true;
        }

        @Override
        public void release() {
            dragging = false;
        }
    }

    /** One row per part: its item, count, name and description; hovering a row shows only that part. */
    static final class PartList implements GuideElement {
        private static final int ROW = 24;
        private final GuideStructure structure;

        PartList(GuideStructure structure) {
            this.structure = structure;
        }

        @Override
        public int height(GuideContext guide, int width) {
            return structure.parts().size() * ROW;
        }

        private ItemStack icon(GuideStructure.Part part) {
            if (part.icon() != null) return part.icon().get();
            for (GuideStructure.Block block : structure.blocks()) {
                if (block.part().equals(part.id())) return new ItemStack(block.state().get().getBlock());
            }
            return ItemStack.EMPTY;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            View view = view(structure);
            List<GuideStructure.Part> parts = structure.parts();
            for (int i = 0; i < parts.size(); i++) {
                GuideStructure.Part part = parts.get(i);
                int ry = y + i * ROW;
                boolean over = mouseX >= x && mouseX < x + width && mouseY >= ry && mouseY < ry + ROW - 2;
                if (over) {
                    view.highlight = part.id();
                    view.highlightTime = Util.getMillis();
                    SteelframePaint.fill(g, x, ry - 1, x + width, ry + ROW - 3, guide.palette().tint());
                }
                ItemStack stack = icon(part);
                guide.itemSlot(g, stack, x, ry, -1, -1);
                Component name = Component.literal(structure.count(part.id()) + "× ").append(stack.getHoverName());
                guide.fittedText(g, name, x + 24, ry + 1, width - 26, guide.palette().heading(), false);
                guide.fittedText(g, part.description(), x + 24, ry + 12, width - 26, guide.palette().body(), false);
            }
        }
    }
}
