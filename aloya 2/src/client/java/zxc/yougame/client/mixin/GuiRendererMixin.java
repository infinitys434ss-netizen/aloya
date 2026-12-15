package zxc.yougame.client.mixin;

import zxc.yougame.client.render.BackdropCapture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
    @Inject(
            method = "draw",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/ProjectionType;)V",
                    shift = At.Shift.AFTER))
    private void aloya$blurBackdrop(CallbackInfo ci) {
        if (BackdropCapture.requested) {
            BackdropCapture.requested = false;
            BackdropCapture.render(Minecraft.getInstance().gameRenderer.mainRenderTarget());
        }
    }
}
