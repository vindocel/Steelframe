package steelframe.impl.guide;

import java.util.ArrayList;
import java.util.List;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideContext;
import steelframe.api.guide.GuideElement;
import steelframe.api.guide.GuideSpread;
import steelframe.api.paint.Canvas;
import steelframe.impl.paint.SteelframePaint;

/**
 * The guide laid out as book pages: the cover page (left) and the contents (right) open the book, then every chapter
 * starts on a left page and flows page after page; long paragraphs continue on the next page, a heading never stays
 * alone at the foot of a page, and a page left blank before a chapter shows one of the book's illustrations.
 */
final class GuideLayout {

    static final int GAP = 5;

    record Placed(GuideElement element, int y, int height) {
    }

    /** {@code chapter} is -1 for the front matter and the decorated blank pages. */
    record Page(int chapter, List<Placed> elements) {
    }

    final Guide guide;
    final List<Guide.Built> chapters;
    final List<Page> pages = new ArrayList<>();
    final int[] chapterStart;

    private final GuideScreen screen;
    private final int width;
    private final int height;
    private List<Placed> current = new ArrayList<>();
    private int y;
    private int chapter = -1;

    private GuideLayout(GuideScreen screen, Guide guide, int width, int height) {
        this.screen = screen;
        this.guide = guide;
        this.chapters = guide.build();
        this.width = width;
        this.height = height;
        this.chapterStart = new int[chapters.size()];
    }

    static GuideLayout build(GuideScreen screen, Guide guide, int width, int height) {
        GuideLayout book = new GuideLayout(screen, guide, width, height);
        book.layout();
        return book;
    }

    int spreads() {
        return Math.max(1, pages.size() / 2);
    }

    private void layout() {
        var palette = guide.palette();
        for (GuideElement e : List.of(new Emblem(), new CenteredText(guide.text("cover.title"), palette.heading()),
                new CenteredText(guide.text("cover.subtitle"), palette.muted()),
                new CenteredText(guide.text("cover.version", guide.version()), palette.muted()),
                GuideElements.spacer(2), GuideElements.text(guide.text("cover.intro"), null, List.of()))) {
            add(e, null);
        }
        closePage();
        add(GuideElements.heading(guide.text("index.title")), null);
        add(new Index(this), null);
        add(GuideElements.text(guide.text("index.howto"), null, List.of()), null);
        closePage();
        for (int c = 0; c < chapters.size(); c++) {
            chapter = -1;
            if (pages.size() % 2 == 1) decoratedPage();
            chapter = c;
            chapterStart[c] = pages.size();
            Guide.Built built = chapters.get(c);
            add(new GuideElements.ChapterTitle(built.icon(), guide.text("chapter." + built.id())), null);
            List<Object> content = built.content();
            for (int i = 0; i < content.size(); i++) {
                Object item = content.get(i);
                if (item instanceof GuideSpread spread) {
                    closePage();
                    if (pages.size() % 2 == 1) decoratedPage();
                    for (GuideElement page : spread.pages(height)) {
                        current.add(new Placed(page, 0, height));
                        closePage();
                    }
                    continue;
                }
                Object next = i + 1 < content.size() ? content.get(i + 1) : null;
                add((GuideElement) item, next instanceof GuideElement element ? element : null);
            }
            closePage();
        }
        chapter = -1;
        if (pages.size() % 2 == 1) decoratedPage();
    }

    private void decoratedPage() {
        current.add(new Placed(new Illustration(pages.size() / 2 % 2), 0, height));
        closePage();
    }

    private void add(GuideElement element, @Nullable GuideElement next) {
        if (element instanceof GuideElements.Text text) {
            addLines(text.lines(screen, width));
            return;
        }
        if (element instanceof GuideElements.Table table) {
            addTable(table);
            return;
        }
        int h = element.height(screen, width);
        if (h <= 0) return;
        int need = h;
        if (element instanceof GuideElements.Heading && next != null) {
            // keep a heading with the start of what follows it
            need += GAP + Math.min(height / 2, firstPart(next));
        }
        if (y > 0 && y + need > height) closePage();
        current.add(new Placed(element, y, h));
        y += h + GAP;
        if (element instanceof GuideElements.Expandable note && screen.expanded(note.key())) {
            addLines(screen.font().split(note.details(), width));
        }
    }

    private int firstPart(GuideElement next) {
        if (next instanceof GuideElements.Text text) {
            return Math.min(2, text.lines(screen, width).size()) * GuideElements.LINE;
        }
        return next.height(screen, width);
    }

    private void addLines(List<FormattedCharSequence> lines) {
        int index = 0;
        while (index < lines.size()) {
            int room = (height - y) / GuideElements.LINE;
            int left = lines.size() - index;
            // never leave a single line of a longer paragraph at the foot of a page
            if (room <= 0 || room == 1 && left > 1 && y > 0) {
                closePage();
                continue;
            }
            int take = Math.min(room, left);
            List<FormattedCharSequence> part = List.copyOf(lines.subList(index, index + take));
            current.add(new Placed(new GuideElements.Lines(part), y, take * GuideElements.LINE));
            y += take * GuideElements.LINE;
            index += take;
            if (index < lines.size()) {
                closePage();
            } else {
                y += GAP;
            }
        }
    }

    /** A table that does not fit continues on the next pages, with its header on each part. */
    private void addTable(GuideElements.Table table) {
        int total = table.rowCount();
        int from = 0;
        do {
            int room = (height - y - 3) / GuideElements.Table.ROW - 1;
            // never start a table with fewer than three rows at the foot of a page
            if (y > 0 && room < Math.min(3, total - from)) {
                closePage();
                continue;
            }
            int take = Math.min(Math.max(1, room), total - from);
            GuideElement part = take == total ? table : table.slice(from, from + take);
            int h = part.height(screen, width);
            current.add(new Placed(part, y, h));
            y += h + GAP;
            from += take;
            if (from < total) closePage();
        } while (from < total);
    }

    private void closePage() {
        if (current.isEmpty()) return;
        pages.add(new Page(chapter, current));
        current = new ArrayList<>();
        y = 0;
    }

    // ---- front matter and decoration ------------------------------------------------------------------------------

    /** The guide's picture on the cover page, centered. */
    final class Emblem implements GuideElement {
        @Override
        public int height(GuideContext context, int width) {
            return 34;
        }

        @Override
        public void render(GuideContext context, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            int size = guide.iconSize();
            canvas.texture(guide.icon(), x + (width - 32) / 2, y + 1, 32, 32, 0, 0, size, size, size, size, 0xFFFFFFFF);
        }
    }

    record CenteredText(Component text, int color) implements GuideElement {
        @Override
        public int height(GuideContext context, int width) {
            return 11;
        }

        @Override
        public void render(GuideContext context, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            context.fittedText(g, text, x, y + 1, width, color, true);
        }
    }

    /** One of the book's page illustrations covering a page that would otherwise stay blank. */
    final class Illustration implements GuideElement {
        private final int variant;

        Illustration(int variant) {
            this.variant = variant;
        }

        @Override
        public int height(GuideContext context, int width) {
            return 0;
        }

        @Override
        public void render(GuideContext context, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            int u = variant == 0 ? 64 : 96;
            canvas.texture(guide.bookTexture(), x - GuideScreen.PAD_X, y - GuideScreen.PAD_TOP,
                    screen.pageWidth(), screen.pageHeight(), u, 0, 32, 48, 128, 128, 0xFFFFFFFF);
        }
    }

    /** The contents: one line per chapter with its page number; clicking a line turns the book to it. */
    static final class Index implements GuideElement {
        private static final int ROW = 14, MIN_ROW = 11, TITLE_ROOM = 20;
        private final GuideLayout book;

        Index(GuideLayout book) {
            this.book = book;
        }

        /** Row height: 14 px, tighter when that would not fit every chapter on the page under the title. */
        private int row() {
            return Math.max(MIN_ROW, Math.min(ROW, (book.height - TITLE_ROOM) / Math.max(1, book.chapters.size())));
        }

        @Override
        public int height(GuideContext context, int width) {
            return book.chapters.size() * row();
        }

        @Override
        public void render(GuideContext context, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            int row = row();
            var palette = book.guide.palette();
            for (int c = 0; c < book.chapters.size(); c++) {
                int ry = y + c * row;
                boolean over = mouseX >= x && mouseX < x + width && mouseY >= ry && mouseY < ry + row;
                if (over) SteelframePaint.fill(g, x - 2, ry, x + width + 2, ry + row, palette.tint());
                //? if >=26.1 {
                g.pose().pushMatrix();
                g.pose().translate(x, ry + (row - 13) / 2.0F);
                g.pose().scale(0.8125F, 0.8125F);
                g.item(book.chapters.get(c).icon().get(), 0, 0);
                g.pose().popMatrix();
                //?} else {
                /*g.pose().pushPose();
                g.pose().translate(x, ry + (row - 13) / 2.0F, 0);
                g.pose().scale(0.8125F, 0.8125F, 1.0F);
                g.renderItem(book.chapters.get(c).icon().get(), 0, 0);
                g.pose().popPose();
                *///?}
                String page = Integer.toString(book.chapterStart[c] + 1);
                int pageW = context.font().width(page);
                int ty = ry + (row - 8) / 2;
                context.fittedText(g, book.guide.text("chapter." + book.chapters.get(c).id()), x + 18, ty,
                        width - 24 - pageW, over ? palette.tip() : palette.heading(), false);
                SteelframePaint.text(g, context.font(), page, x + width - pageW, ty, palette.muted(), false);
            }
        }

        @Override
        public boolean click(GuideContext context, double mouseX, double mouseY, int x, int y, int width, int button) {
            int c = (int) ((mouseY - y) / row());
            if (c < 0 || c >= book.chapters.size() || mouseX < x || mouseX >= x + width) return false;
            context.turnTo(book.chapterStart[c] / 2);
            return true;
        }
    }
}
