package steelframe.impl.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;

/** The arithmetic of the structure viewer, without anything of the client: size, picking and liquid surfaces. */
public final class StructureGeometry {

    /** How far an open liquid surface stays from the face of a block it would share a plane with. */
    private static final float PIXEL = 1 / 16F;
    private static final float EPS = 1.0E-4F;

    private StructureGeometry() {
    }

    /** What the viewer shows: one height or all of them, one part or all of them, with or without the outside. */
    public record Filter(@Nullable Integer height, @Nullable String part, boolean withoutShell) {

        public boolean whole() {
            return height == null;
        }

        public boolean shows(GuideStructure structure, GuideStructure.Block block) {
            if (height != null && block.y() != height) return false;
            if (part != null) return structure.partOf(block).equals(part);
            return !withoutShell || height != null || !structure.isShell(block);
        }
    }

    /** The box around every block; block (x, y, z) goes from x, y, z to x + 1, y + 1, z + 1. */
    public record Bounds(int x0, int y0, int z0, int x1, int y1, int z1) {

        public static Bounds of(List<GuideStructure.Block> blocks) {
            if (blocks.isEmpty()) return new Bounds(0, 0, 0, 1, 1, 1);
            int x0 = Integer.MAX_VALUE, y0 = x0, z0 = x0, x1 = Integer.MIN_VALUE, y1 = x1, z1 = x1;
            for (GuideStructure.Block block : blocks) {
                x0 = Math.min(x0, block.x());
                y0 = Math.min(y0, block.y());
                z0 = Math.min(z0, block.z());
                x1 = Math.max(x1, block.x() + 1);
                y1 = Math.max(y1, block.y() + 1);
                z1 = Math.max(z1, block.z() + 1);
            }
            return new Bounds(x0, y0, z0, x1, y1, z1);
        }

        public float centerX() {
            return (x0 + x1) / 2F;
        }

        public float centerY() {
            return (y0 + y1) / 2F;
        }

        public float centerZ() {
            return (z0 + z1) / 2F;
        }

        public int longest() {
            return Math.max(x1 - x0, Math.max(y1 - y0, z1 - z0));
        }

        /** Half of the diagonal: the farthest any corner gets from the center, however the structure is turned. */
        public float radius() {
            float w = x1 - x0, h = y1 - y0, d = z1 - z0;
            return (float) Math.sqrt(w * w + h * h + d * d) / 2;
        }
    }

    /** The turn of the view: the world's Y up on the screen, X to the right, and Z towards the reader. */
    public static Matrix3f turn(float yaw, float pitch) {
        return new Matrix3f().rotateX((float) Math.toRadians(pitch)).rotateY((float) Math.toRadians(yaw));
    }

    /**
     * The block seen at (right, down) from the middle of the picture, in blocks, or null. The view is orthographic, so
     * every point of the picture looks straight ahead.
     */
    public static GuideStructure.@Nullable Block pick(GuideStructure structure, Filter filter, float yaw, float pitch,
                                                      double right, double down) {
        Bounds bounds = Bounds.of(structure.blocks());
        Matrix3f back = turn(yaw, pitch).transpose();
        Vector3f from = back.transform(new Vector3f((float) right, (float) -down, bounds.radius() + 1))
                .add(bounds.centerX(), bounds.centerY(), bounds.centerZ());
        Vector3f towards = back.transform(new Vector3f(0, 0, -1));
        GuideStructure.Block nearest = null;
        float best = Float.POSITIVE_INFINITY;
        for (GuideStructure.Block block : structure.blocks()) {
            float distance = distance(from, towards, block);
            if (distance < best && filter.shows(structure, block)) {
                best = distance;
                nearest = block;
            }
        }
        return nearest;
    }

    /** Where the ray enters the block's cube, or infinity when it misses. */
    private static float distance(Vector3f from, Vector3f towards, GuideStructure.Block block) {
        float enter = Float.NEGATIVE_INFINITY, leave = Float.POSITIVE_INFINITY;
        for (int axis = 0; axis < 3; axis++) {
            float low = axis == 0 ? block.x() : axis == 1 ? block.y() : block.z();
            float origin = from.get(axis), step = towards.get(axis);
            if (Math.abs(step) < 1.0E-7F) {
                if (origin < low || origin > low + 1) return Float.POSITIVE_INFINITY;
                continue;
            }
            float a = (low - origin) / step, b = (low + 1 - origin) / step;
            enter = Math.max(enter, Math.min(a, b));
            leave = Math.min(leave, Math.max(a, b));
        }
        return enter <= leave ? enter : Float.POSITIVE_INFINITY;
    }

    /** One rectangle of a liquid's surface, at most a block wide, with its four corners counterclockwise from outside. */
    public record Face(int axis, boolean positive, float plane, float u0, float v0, float u1, float v1) {

        /** Corner {@code index} on the axis {@code coordinate} (0 to 2 for X, Y, Z). */
        public float corner(int index, int coordinate) {
            if (coordinate == axis) return plane;
            int turn = positive ? index : 3 - index;
            if (coordinate == (axis + 1) % 3) return turn == 1 || turn == 2 ? u1 : u0;
            return turn >= 2 ? v1 : v0;
        }
    }

    /**
     * The outside of each liquid: nothing is drawn where two boxes touch, and an open side lying exactly between two
     * blocks is pulled a pixel in. The result has one list of faces per liquid, in the same order.
     */
    public static List<List<Face>> surfaces(List<GuideStructure.Liquid> liquids) {
        List<float[]> boxes = new ArrayList<>();
        for (GuideStructure.Liquid l : liquids) boxes.add(new float[]{l.x0(), l.y0(), l.z0(), l.x1(), l.y1(), l.z1()});
        List<List<float[]>> touching = new ArrayList<>();
        List<float[]> pulled = new ArrayList<>();
        for (float[] box : boxes) {
            List<float[]> near = new ArrayList<>();
            for (float[] other : boxes) {
                if (other != box && overlaps(box, other, 0) && overlaps(box, other, 1) && overlaps(box, other, 2)) near.add(other);
            }
            touching.add(near);
            float[] inside = box.clone();
            for (int side = 0; side < 6; side++) {
                int axis = side % 3;
                boolean positive = side >= 3;
                boolean open = near.stream().noneMatch(other -> beyond(box, other, axis, positive));
                if (open && Math.abs(box[side] - Math.round(box[side])) < EPS) inside[side] += positive ? -PIXEL : PIXEL;
            }
            pulled.add(inside);
        }
        List<List<Face>> result = new ArrayList<>();
        for (int i = 0; i < boxes.size(); i++) {
            float[] box = boxes.get(i), inside = pulled.get(i);
            List<Face> faces = new ArrayList<>();
            for (int side = 0; side < 6; side++) {
                int axis = side % 3, u = (axis + 1) % 3, v = (axis + 2) % 3;
                boolean positive = side >= 3;
                List<float[]> covers = touching.get(i).stream().filter(other -> beyond(box, other, axis, positive)).toList();
                List<Float> us = cuts(inside, covers, u), vs = cuts(inside, covers, v);
                for (int a = 0; a + 1 < us.size(); a++) {
                    for (int b = 0; b + 1 < vs.size(); b++) {
                        float u0 = us.get(a), u1 = us.get(a + 1), v0 = vs.get(b), v1 = vs.get(b + 1);
                        float mu = (u0 + u1) / 2, mv = (v0 + v1) / 2;
                        if (covers.stream().noneMatch(o -> mu > o[u] && mu < o[u + 3] && mv > o[v] && mv < o[v + 3])) {
                            faces.add(new Face(axis, positive, inside[side], u0, v0, u1, v1));
                        }
                    }
                }
            }
            result.add(List.copyOf(faces));
        }
        return result;
    }

    private static boolean overlaps(float[] a, float[] b, int axis) {
        return a[axis] <= b[axis + 3] + EPS && b[axis] <= a[axis + 3] + EPS;
    }

    /** True when {@code other} continues the box past that side, covering some of it. */
    private static boolean beyond(float[] box, float[] other, int axis, boolean positive) {
        float plane = box[positive ? axis + 3 : axis];
        boolean past = positive ? other[axis] <= plane + EPS && other[axis + 3] > plane + EPS
                : other[axis + 3] >= plane - EPS && other[axis] < plane - EPS;
        int u = (axis + 1) % 3, v = (axis + 2) % 3;
        return past && other[u + 3] > box[u] + EPS && other[u] < box[u + 3] - EPS
                && other[v + 3] > box[v] + EPS && other[v] < box[v + 3] - EPS;
    }

    /** Where a side is cut on one axis: at its ends, between blocks (one texture each) and at its neighbours' edges. */
    private static List<Float> cuts(float[] box, List<float[]> covers, int axis) {
        float low = box[axis], high = box[axis + 3];
        TreeSet<Float> cuts = new TreeSet<>();
        for (int edge = (int) Math.floor(low) + 1; edge < high; edge++) cuts.add((float) edge);
        for (float[] cover : covers) {
            cuts.add(cover[axis]);
            cuts.add(cover[axis + 3]);
        }
        List<Float> result = new ArrayList<>();
        result.add(low);
        for (float cut : cuts) {
            if (cut > result.getLast() + EPS && cut < high - EPS) result.add(cut);
        }
        result.add(high);
        return result;
    }
}
