package zxc.yougame.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2fc;

final class QuadState implements GuiElementRenderState {
    static final int CARD = 0, RECT = 1, RESTORE = 2;
    private static final float PAD = 1f;

    private final int kind, color;
    private final Matrix3x2fc pose;
    private final float cx, cy, hw, hh;
    private final ScreenRectangle scissor, bounds;

    QuadState(int kind, Matrix3x2fc pose, float cx, float cy, float hw, float hh, int color, ScreenRectangle scissor) {
        this.kind = kind;
        this.pose = pose;
        this.cx = cx;
        this.cy = cy;
        this.hw = hw + PAD;
        this.hh = hh + PAD;
        this.color = color;
        this.scissor = scissor;
        ScreenRectangle r = new ScreenRectangle((int) Math.floor(cx - this.hw), (int) Math.floor(cy - this.hh),
                (int) Math.ceil(this.hw * 2) + 1, (int) Math.ceil(this.hh * 2) + 1).transformMaxBounds(pose);
        ScreenRectangle b = scissor != null ? scissor.intersection(r) : r;
        this.bounds = b != null ? b : ScreenRectangle.empty();
    }

    boolean isCulled() {
        return bounds.width() <= 0 || bounds.height() <= 0;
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
        return switch (kind) {
            case CARD -> Pipelines.CARD;
            case RECT -> Pipelines.RECT;
            default -> Pipelines.RESTORE;
        };
    }

    @Override
    public TextureSetup textureSetup() {
        return switch (kind) {
            case CARD -> BackdropCapture.prepareBlurred();
            case RECT -> TextureSetup.noTexture();
            default -> BackdropCapture.prepare();
        };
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
