package steelframe.api.guide;

import java.util.List;

/**
 * Content that takes whole pages of its own, starting on a left page (a structure viewer and its parts list, a
 * calculator): each element returned gets one page.
 */
public interface GuideSpread {

    /** The pages, in order; {@code pageHeight} is the height of a page's content area. */
    List<GuideElement> pages(int pageHeight);
}
