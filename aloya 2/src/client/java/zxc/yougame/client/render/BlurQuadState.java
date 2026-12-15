package zxc.yougame.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2fc;

final class BlurQuadState implements GuiElementRenderState {
    private final Matrix3x2fc pose;
    private final float cx, cy, hw, hh;
    private final int color;
    private final ScreenRectangle bounds;

    BlurQuadState(Matrix3x2fc pose, float cx, float cy, float halfWidth, float halfHeight, int radius) {
        this.pose = pose;
        this.cx = cx;
        this.cy = cy;
        this.hw = halfWidth + 1f;
        this.hh = halfHeight + 1f;
        this.color = Look.pack(radius, 0f);
        this.bounds = new ScreenRectangle(
                (int) Math.floor(cx - hw), (int) Math.floor(cy - hh),
                (int) Math.ceil(hw * 2) + 1, (int) Math.ceil(hh * 2) + 1).transformMaxBounds(pose);
    }

    @Override
    public void buildVertices(VertexConsumer vc) {
        float x0 = cx - hw, y0 = cy - hh, x1 = cx + hw, y1 = cy + hh;
        v(vc, x0, y0);
        v(vc, x0, y1);
        v(vc, x1, y1);
        v(vc, x1, y0);
    }

    private void v(VertexConsumer vc, float x, float y) {
        vc.addVertexWith2DPose(pose, x, y).setUv(x - cx, y - cy).setColor(color);
    }

    @Override
    public GuiPipeline pipeline() {
        return Pipelines.PANEL;
    }

    @Override
    public TextureSetup textureSetup() {
        return BackdropCapture.prepareBlurred();
    }

    @Override
    public ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public ScreenRectangle bounds() {
        return bounds;
    }
}
