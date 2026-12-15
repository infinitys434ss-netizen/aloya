package zxc.yougame.client.render;

import zxc.yougame.client.mixin.GuiGraphicsExtractorAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class Draw {
    private static Matrix3x2f poseCache;

    public static Matrix3x2fc pose(GuiGraphicsExtractor g) {
        Matrix3x2f cached = poseCache;
        if (cached == null || !cached.equals(g.pose())) {
            cached = new Matrix3x2f(g.pose());
            poseCache = cached;
        }
        return cached;
    }

    private static void add(GuiGraphicsExtractor g, QuadState s) {
        if (s.isCulled()) {
            return;
        }
        ((GuiGraphicsExtractorAccessor) g).aloya$guiRenderState().addGuiElement(s);
    }

    public static void card(GuiGraphicsExtractor g, float x, float y, float w, float h, int radius, float hover, ScreenRectangle clip) {
        if (w <= 0 || h <= 0) {
            return;
        }
        add(g, new QuadState(QuadState.CARD, pose(g), x + w / 2f, y + h / 2f, w / 2f, h / 2f, Look.pack(radius, hover), clip));
    }

    public static void rect(GuiGraphicsExtractor g, float x, float y, float w, float h, int argb, ScreenRectangle clip) {
        if (w <= 0 || h <= 0 || (argb >>> 24) == 0) {
            return;
        }
        add(g, new QuadState(QuadState.RECT, pose(g), x + w / 2f, y + h / 2f, w / 2f, h / 2f, argb, clip));
    }

    static void restore(GuiGraphicsExtractor g, int sw, int sh) {
        add(g, new QuadState(QuadState.RESTORE, pose(g), sw / 2f, sh / 2f, sw / 2f, sh / 2f, 0xFFFFFFFF, null));
    }

    private Draw() {
    }
}
