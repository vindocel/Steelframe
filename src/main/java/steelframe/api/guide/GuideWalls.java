package steelframe.api.guide;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;

/**
 * Which walls of a {@link GuideStructure} are glass: one choice for every wall, plus the single blocks the reader
 * switched by clicking them. A structure makes its own, starting with glass walls; give it yours with
 * {@link GuideStructure.Builder#wallChoice} to keep the choice when the structure is built again (a calculator that
 * changes the size of the machine) and to hear about each change.
 *
 * <pre>{@code
 * private final GuideWalls walls = new GuideWalls(true).onChange(this::recalculate);
 * }</pre>
 */
public final class GuideWalls {

    private final Set<Long> switched = new HashSet<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private boolean glass;
    private int revision;

    /** Every wall glass, or every wall casing. */
    public GuideWalls(boolean glass) {
        this.glass = glass;
    }

    /** Runs {@code listener} after every change, on the client thread. */
    public GuideWalls onChange(Runnable listener) {
        listeners.add(listener);
        return this;
    }

    /** What the walls nobody switched are: true for glass. */
    public boolean glass() {
        return glass;
    }

    /** Makes every wall glass or casing, forgetting the blocks switched one by one. */
    public void setAll(boolean glass) {
        if (this.glass == glass && switched.isEmpty()) return;
        this.glass = glass;
        switched.clear();
        changed();
    }

    /** True when the wall block at (x, y, z) is glass. */
    public boolean isGlass(int x, int y, int z) {
        return glass != switched.contains(BlockPos.asLong(x, y, z));
    }

    /** Makes the wall block at (x, y, z) glass or casing. */
    public void set(int x, int y, int z, boolean glass) {
        if (isGlass(x, y, z) != glass) toggle(x, y, z);
    }

    /** Switches the wall block at (x, y, z) between casing and glass, as a click on it does. */
    public void toggle(int x, int y, int z) {
        long pos = BlockPos.asLong(x, y, z);
        if (!switched.remove(pos)) switched.add(pos);
        changed();
    }

    /** True when some blocks were switched apart from the rest. */
    public boolean mixed() {
        return !switched.isEmpty();
    }

    /** A number that grows with every change, to know when something worked out from the walls is out of date. */
    public int revision() {
        return revision;
    }

    private void changed() {
        revision++;
        for (Runnable listener : List.copyOf(listeners)) listener.run();
    }
}
