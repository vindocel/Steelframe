package steelframe.impl.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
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
import steelframe.api.guide.GuideWalls;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Styles;
import steelframe.api.theme.Theme;
import steelframe.api.widget.WidgetState;
import steelframe.impl.paint.SteelframePaint;

/**
 * The 3D viewer of a guide structure and its parts list (from the Dimensional Flux Miner guide): drag to turn it, the
 * wheel zooms and the right button moves it; one layer at a time, the loose parts or the formed machine; a click on a
 * wall makes that block casing or glass. Hovering a part in the list shows only that part.
 */
public final class StructureViewer {

    private static final int VIEW_HEIGHT = 130, BUTTON_H = 14, GAP = 4, ROW_GAP = 2;
    /** The line of text above the picture. */
    private static final int PICTURE_TOP = 13;
    private static final int WINDOW = 0xFF343442, WINDOW_EDGE = 0xFF22232F, WINDOW_TEXT = 0xFFB5AEB8;
    private static final int HOVERED_WALL = 0xFFFFD91A;
    private static final float MIN_ZOOM = 0.75F, MAX_ZOOM = 12F;
    /** A press that moves less than this many pixels is a click. */
    private static final double CLICK = 3;

    /** How a structure is being viewed, kept while the game runs. */
    static final class View {
        float yaw = 35, pitch = 28, zoom = 1, panX, panY;
        boolean autoRotate = true, formed, animated = true;
        StructureMesh.Shell shell = StructureMesh.Shell.SOLID;
        /** 0 = every layer, 1 = the bottom one, and so on. */
        int layer;
        @Nullable
        String highlight;
        long highlightTime, lastFrame;
        float[] angles = {};
        @Nullable
        StructureMesh mesh;

        @Nullable
        String highlight() {
            return Util.getMillis() - highlightTime < 150 ? highlight : null;
        }

        StructureGeometry.Filter filter(GuideStructure structure) {
            return new StructureGeometry.Filter(layer == 0 ? null : structure.layers().get(layer - 1), highlight(),
                    shell == StructureMesh.Shell.HIDDEN);
        }

        /** The faces to draw now, worked out again only when something changed. */
        StructureMesh mesh(GuideStructure structure) {
            StructureMesh.Key key = StructureMesh.key(structure, filter(structure), shell);
            if (mesh == null || !mesh.key.equals(key)) mesh = new StructureMesh(key);
            return mesh;
        }
    }

    private static final Map<GuideStructure, View> VIEWS = new WeakHashMap<>();
    private static final Map<String, View> NAMED = new HashMap<>();

    private StructureViewer() {
    }

    /** Shows only {@code part} for a moment; the caller repeats it every frame while it applies. */
    public static void highlight(GuideStructure structure, String part) {
        if (structure.parts().stream().noneMatch(known -> known.id().equals(part))) return;
        View view = view(structure);
        view.highlight = part;
        view.highlightTime = Util.getMillis();
    }

    static View view(GuideStructure structure) {
        View view = structure.id() == null ? VIEWS.computeIfAbsent(structure, key -> new View())
                : NAMED.computeIfAbsent(structure.id(), key -> new View());
        // a structure built again under the same name may have fewer layers
        if (view.layer > structure.layers().size()) view.layer = 0;
        return view;
    }

    /** The viewer with its usual height. */
    public static GuideElement viewer(GuideStructure structure) {
        return new Viewer(structure, 0);
    }

    /** The viewer {@code height} pixels tall, buttons included. */
    public static GuideElement viewer(GuideStructure structure, int height) {
        return new Viewer(structure, height);
    }

    public static GuideElement partList(GuideStructure structure) {
        return new PartList(structure);
    }

    /** The whole structure as one picture, for a view that keeps its own angle and size. */
    public static StructureRenderer.Scene scene(GuideStructure structure, float yaw, float pitch, float scale) {
        return new StructureRenderer.Scene(structure, view(structure).mesh(structure), new float[structure.rotors().size()],
                List.of(), yaw, pitch, scale, 0, 0);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("steelframe.guide.viewer." + key, args);
    }

    /** One button under the picture; {@code widest} fits every label it can show, {@code press} gets true for a click that goes back. */
    private record Control(Component label, int widest, boolean enabled, Consumer<Boolean> press) {
    }

    /** The 3D view with the buttons that apply to its structure. */
    static final class Viewer implements GuideElement {
        private final GuideStructure structure;
        private final StructureGeometry.Bounds bounds;
        private final int height;
        private boolean dragging, panning;
        private double moved;
        private GuideStructure.@Nullable Block pressed;
        @Nullable
        private GuideContext pressedIn;

        Viewer(GuideStructure structure, int height) {
            this.structure = structure;
            this.bounds = StructureGeometry.Bounds.of(structure.blocks());
            this.height = height;
        }

        /** Three buttons to a row, or two where a label would not fit. */
        private static int perRow(List<Control> controls, int width) {
            int third = (width - 2 * GAP) / 3;
            return controls.stream().allMatch(control -> control.widest + 6 <= third) ? 3 : 2;
        }

        private int buttonsHeight(int width) {
            List<Control> controls = controls();
            int perRow = perRow(controls, width);
            return (controls.size() + perRow - 1) / perRow * (BUTTON_H + ROW_GAP) - ROW_GAP;
        }

        @Override
        public int height(GuideContext guide, int width) {
            int buttons = buttonsHeight(width);
            return height <= 0 ? VIEW_HEIGHT - BUTTON_H + buttons : Math.max(height, buttons + GAP + 40);
        }

        private int viewHeight(GuideContext guide, int width) {
            return height(guide, width) - buttonsHeight(width) - GAP;
        }

        private static int widest(Component... labels) {
            int widest = 0;
            for (Component label : labels) widest = Math.max(widest, Minecraft.getInstance().font.width(label));
            return widest;
        }

        private List<Control> controls() {
            View view = view(structure);
            List<Control> controls = new ArrayList<>();
            int layers = structure.layers().size();
            controls.add(new Control(view.layer == 0 ? t("layer_all") : t("layer", view.layer), widest(t("layer_all"), t("layer", layers)), !view.formed,
                    back -> view.layer = Math.floorMod(view.layer + (back ? -1 : 1), layers + 1)));
            if (structure.formed() != null || structure.walls().isEmpty() && !structure.hasShell() && structure.rotors().isEmpty()) {
                controls.add(new Control(t(view.formed ? "formed" : "parts"), widest(t("formed"), t("parts")), structure.formed() != null,
                        back -> view.formed = !view.formed));
            }
            controls.add(new Control(t(view.autoRotate ? "rotate_on" : "rotate_off"), widest(t("rotate_on"), t("rotate_off")), true,
                    back -> view.autoRotate = !view.autoRotate));
            if (!structure.walls().isEmpty()) {
                GuideWalls walls = structure.wallChoice();
                controls.add(new Control(t(walls.mixed() ? "walls_mixed" : walls.glass() ? "walls_glass" : "walls_casing"),
                        widest(t("walls_mixed"), t("walls_glass"), t("walls_casing")), !view.formed, back -> walls.setAll(!walls.glass())));
            }
            if (structure.hasShell()) {
                StructureMesh.Shell[] looks = StructureMesh.Shell.values();
                controls.add(new Control(t("shell_" + view.shell.name().toLowerCase(Locale.ROOT)),
                        widest(t("shell_solid"), t("shell_clear"), t("shell_hidden")), !view.formed && view.layer == 0,
                        back -> view.shell = looks[Math.floorMod(view.shell.ordinal() + (back ? -1 : 1), looks.length)]));
            }
            if (!structure.rotors().isEmpty()) {
                controls.add(new Control(t(view.animated ? "animation_on" : "animation_off"),
                        widest(t("animation_on"), t("animation_off")), !view.formed && view.layer == 0,
                        back -> view.animated = !view.animated));
            }
            return controls;
        }

        /** Runs {@code action} with the place of each button: x, y and width. */
        private static void place(List<Control> controls, int x, int y, int width, Place action) {
            int perRow = perRow(controls, width);
            for (int i = 0; i < controls.size(); i++) {
                int row = i / perRow, column = i % perRow;
                int inRow = Math.min(perRow, controls.size() - row * perRow);
                int bw = (width - (inRow - 1) * GAP) / inRow;
                int left = column * (bw + GAP);
                action.at(controls.get(i), x + left, y + row * (BUTTON_H + ROW_GAP), column == inRow - 1 ? width - left : bw);
            }
        }

        private interface Place {
            void at(Control control, int x, int y, int width);
        }

        /** GUI pixels per block. */
        private float scale(View view, int width, int viewH) {
            return view.zoom * Math.min(width, viewH - PICTURE_TOP) / Math.max(4.6F, bounds.longest() * 1.55F);
        }

        /** The block under the pointer, or null; the picture is drawn from (x + 1, y + PICTURE_TOP) to its bottom right corner. */
        private GuideStructure.@Nullable Block blockAt(View view, double mouseX, double mouseY, int x, int y, int width, int viewH) {
            if (view.formed || mouseX < x + 1 || mouseX >= x + width - 1 || mouseY < y + PICTURE_TOP || mouseY >= y + viewH - 1) return null;
            float scale = scale(view, width, viewH);
            return StructureGeometry.pick(structure, view.filter(structure), view.yaw, view.pitch,
                    (mouseX - (x + width / 2.0) - view.panX) / scale, (mouseY - (y + PICTURE_TOP + y + viewH - 1) / 2.0 - view.panY) / scale);
        }

        private GuideStructure.@Nullable Block wallAt(View view, double mouseX, double mouseY, int x, int y, int width, int viewH) {
            if (structure.walls().isEmpty()) return null;
            GuideStructure.Block block = blockAt(view, mouseX, mouseY, x, y, width, viewH);
            return block != null && structure.isWall(block) ? block : null;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            View view = view(structure);
            int viewH = viewHeight(guide, width);
            SteelframePaint.fill(g, x, y, x + width, y + viewH, WINDOW_EDGE);
            SteelframePaint.fill(g, x + 1, y + 1, x + width - 1, y + viewH - 1, WINDOW);
            advance(view);
            if (!guide.turning()) {
                boolean formed = view.formed && structure.formed() != null;
                StructureMesh mesh = formed ? null : view.mesh(structure);
                List<GuideStructure.Mark> marks = new ArrayList<>();
                if (mesh != null) {
                    marks.addAll(mesh.marks);
                    GuideStructure.Block wall = dragging || mouseX < 0 ? null : wallAt(view, mouseX, mouseY, x, y, width, viewH);
                    if (wall != null) marks.add(new GuideStructure.Mark(wall.x(), wall.y(), wall.z(), HOVERED_WALL));
                }
                var scene = new StructureRenderer.Scene(structure, mesh, view.angles.clone(), marks, view.yaw, view.pitch,
                        scale(view, width, viewH), view.panX, view.panY);
                //? if >=26.1 {
                g.submitPictureInPictureRenderState(new StructureRenderer.State(scene, x + 1, y + PICTURE_TOP, x + width - 1, y + viewH - 1,
                        g.peekScissorStack()));
                //?} else {
                /*StructureRenderer.render(Canvas.of(g, guide.font(), Theme.LIGHT), scene, x + 1, y + PICTURE_TOP, x + width - 1, y + viewH - 1);
                *///?}
            }
            guide.fittedText(g, t(structure.walls().isEmpty() ? "drag" : "drag_walls"), x + 4, y + 4, width - 8, WINDOW_TEXT, false);
            place(controls(), x, y + viewH + GAP, width, (control, bx, by, bw) ->
                    button(guide, g, bx, by, bw, control.label, mouseX, mouseY, control.enabled));
        }

        /** Turns the view and the rotors by the time since the last frame. */
        private void advance(View view) {
            long now = Util.getMillis();
            // a book left closed goes on from where it was
            float passed = view.lastFrame == 0 ? 0 : Math.min(now - view.lastFrame, 250);
            view.lastFrame = now;
            if (view.autoRotate && !dragging) view.yaw = (view.yaw + passed * 0.02F) % 360.0F;
            List<GuideStructure.Rotor> rotors = structure.rotors();
            if (view.angles.length != rotors.size()) view.angles = new float[rotors.size()];
            if (!view.animated) return;
            for (int i = 0; i < view.angles.length; i++) {
                view.angles[i] = (float) ((view.angles[i] + rotors.get(i).rpm().getAsDouble() * passed * 360 / 60000) % 360);
            }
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

        @Override
        public boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
            View view = view(structure);
            int viewH = viewHeight(guide, width);
            boolean[] used = {false};
            place(controls(), x, y + viewH + GAP, width, (control, bx, by, bw) -> {
                if (control.enabled && mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + BUTTON_H) {
                    control.press.accept(button == 1);
                    used[0] = true;
                }
            });
            if (used[0]) {
                guide.playClick();
                return true;
            }
            if (mouseY >= y && mouseY < y + viewH && mouseX >= x && mouseX < x + width) {
                dragging = true;
                panning = button == 1;
                moved = 0;
                pressed = panning ? null : wallAt(view, mouseX, mouseY, x, y, width, viewH);
                pressedIn = guide;
                return true;
            }
            return false;
        }

        @Override
        public boolean drag(GuideContext guide, double dragX, double dragY) {
            if (!dragging) return false;
            View view = view(structure);
            moved += Math.abs(dragX) + Math.abs(dragY);
            if (panning) {
                view.panX += (float) dragX;
                view.panY += (float) dragY;
            } else if (pressed == null || moved > CLICK) {
                view.yaw = (float) ((view.yaw + dragX * 1.5) % 360.0);
                view.pitch = Math.clamp((float) (view.pitch + dragY * 1.2), -10.0F, 85.0F);
            }
            return true;
        }

        @Override
        public void release() {
            if (pressed != null && moved <= CLICK) {
                structure.wallChoice().toggle(pressed.x(), pressed.y(), pressed.z());
                if (pressedIn != null) pressedIn.playClick();
            }
            dragging = false;
            pressed = null;
            pressedIn = null;
        }

        @Override
        public boolean scroll(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, double amount) {
            if (mouseY >= y + viewHeight(guide, width)) return false;
            View view = view(structure);
            view.zoom = Math.clamp((float) (view.zoom * Math.pow(1.2, amount)), MIN_ZOOM, MAX_ZOOM);
            // zoomed out again, the structure is back in the middle
            if (view.zoom <= 1) view.panX = view.panY = 0;
            return true;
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
            for (GuideStructure.Walls walls : structure.walls()) {
                if (walls.glassPart().equals(part.id())) return new ItemStack(walls.glass().get().getBlock());
            }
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
                    highlight(structure, part.id());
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
