package steelframe.impl.paint;

import steelframe.api.paint.Canvas;

/** Draws through a canvas turned a quarter clockwise around a point, whatever the game version. Internal. */
public final class Turn {

    private Turn() {
    }

    /**
     * Runs {@code drawing} with the canvas turned 90 degrees clockwise around (x, y): what is drawn going down from
     * (0, 0) lands going left from (x, y), and what is drawn going right lands going down.
     */
    public static void quarter(Canvas c, int x, int y, Runnable drawing) {
        var pose = c.graphics().pose();
        //? if >=26.1 {
        pose.pushMatrix();
        pose.translate(x, y);
        pose.rotate((float) (Math.PI / 2));
        try {
            drawing.run();
        } finally {
            pose.popMatrix();
        }
        //?} else {
        /*pose.pushPose();
        pose.translate(x, y, 0);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90));
        try {
            drawing.run();
        } finally {
            pose.popPose();
        }
        *///?}
    }
}
