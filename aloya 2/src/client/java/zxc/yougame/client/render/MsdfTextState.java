package zxc.yougame.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2fc;

public final class MsdfTextState implements GuiElementRenderState {

    public static final class Layout {
        public final float[] quads;
        public final int count;
        public final float width;
        final float minX, minY, maxX, maxY;

        public Layout(float[] quads, int count, float width) {
            this.quads = quads;
            this.count = count;
            this.width = width;
            float mnX = Float.MAX_VALUE, mnY = Float.MAX_VALUE, mxX = -Float.MAX_VALUE, mxY = -Float.MAX_VALUE;
            for (int i = 0; i < count; i++) {
                int o = i * 8;
                mnX = Math.min(mnX, quads[o]);
                mnY = Math.min(mnY, quads[o + 1]);
                mxX = Math.max(mxX, quads[o + 2]);
                mxY = Math.max(mxY, quads[o + 3]);
            }
            this.minX = mnX;
            this.minY = mnY;
            this.maxX = mxX;
            this.maxY = mxY;
        }
    }

    private final TextureSetup textures;
    private final Matrix3x2fc pose;
    private final Layout layout;
    private final float ox, oy;
    private final int color;
    private final ScreenRectangle scissor;
    private final ScreenRectangle bounds;

    public MsdfTextState(TextureSetup textures, Matrix3x2fc pose, Layout layout, float ox, float oy, int color, ScreenRectangle scissor) {
        this.textures = textures;
        this.pose = pose;
        this.layout = layout;
        this.ox = ox;
        this.oy = oy;
        this.color = color;
        this.scissor = scissor;
        ScreenRectangle r = layout.count == 0 ? ScreenRectangle.empty() : new ScreenRectangle(
                (int) Math.floor(layout.minX + ox), (int) Math.floor(layout.minY + oy),
                (int) Math.ceil(layout.maxX - layout.minX) + 1, (int) Math.ceil(layout.maxY - layout.minY) + 1).transformMaxBounds(pose);
        ScreenRectangle b = scissor != null ? scissor.intersection(r) : r;
        this.bounds = b != null ? b : ScreenRectangle.empty();
    }

    public boolean isCulled() {
        return layout.count == 0 || bounds.width() <= 0 || bounds.height() <= 0;
    }

    @Override
    public void buildVertices(VertexConsumer vc) {
        float[] quads = layout.quads;
        for (int i = 0, n = layout.count; i < n; i++) {
            int o = i * 8;
            float x0 = quads[o] + ox, y0 = quads[o + 1] + oy, x1 = quads[o + 2] + ox, y1 = quads[o + 3] + oy;
            float u0 = quads[o + 4], v0 = quads[o + 5], u1 = quads[o + 6], v1 = quads[o + 7];
            vc.addVertexWith2DPose(pose, x0, y0).setUv(u0, v0).setColor(color);
            vc.addVertexWith2DPose(pose, x0, y1).setUv(u0, v1).setColor(color);
            vc.addVertexWith2DPose(pose, x1, y1).setUv(u1, v1).setColor(color);
            vc.addVertexWith2DPose(pose, x1, y0).setUv(u1, v0).setColor(color);
        }
    }

    @Override
    public GuiPipeline pipeline() {
        return Pipelines.MSDF_TEXT;
    }

    @Override
    public TextureSetup textureSetup() {
        return textures;
    }

    @Override
    public ScreenRectangle scissorArea() {
        return scissor;
    }

    @Override
    public ScreenRectangle bounds() {
        return bounds;
    }
}
