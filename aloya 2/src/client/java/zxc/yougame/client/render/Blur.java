package zxc.yougame.client.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import zxc.yougame.client.mixin.GuiGraphicsExtractorAccessor;

public final class Blur {
    /** Запросить захват и блюр фона. Вызывать перед отрисовкой панелей. */
    public static void begin(GuiGraphicsExtractor g) {
        g.nextStratum();
        BackdropCapture.configure();
        BackdropCapture.requested = true;
    }

    /** Размытая панель со скруглением (радиус 0..31) без тени. */
    public static void panel(GuiGraphicsExtractor g, float x, float y, float w, float h, int radius) {
        if (w <= 0 || h <= 0) {
            return;
        }
        ((GuiGraphicsExtractorAccessor) g).aloya$guiRenderState().addGuiElement(
                new BlurQuadState(Draw.pose(g), x + w / 2f, y + h / 2f, w / 2f, h / 2f, radius));
    }

    private Blur() {
    }
}
