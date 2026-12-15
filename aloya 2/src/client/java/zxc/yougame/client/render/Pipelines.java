package zxc.yougame.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

final class Pipelines {
    static final GuiPipeline CARD = GuiPipeline.of(() -> guiBase("card", "quad")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build());

    static final GuiPipeline PANEL = GuiPipeline.of(() -> guiBase("panel", "quad")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build());

    static final GuiPipeline RECT = GuiPipeline.of(() -> guiBase("rect", "rect")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build());

    static final GuiPipeline RESTORE = GuiPipeline.of(() -> guiBase("restore", "quad")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build());

    static final GuiPipeline MSDF_TEXT = GuiPipeline.of(() -> guiBase("msdf_text")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build());

    private static RenderPipeline blurDown, blurUp, blurH, blurV;

    static RenderPipeline blurDown() {
        if (blurDown == null) {
            blurDown = post("blur_down");
        }
        return blurDown;
    }

    static RenderPipeline blurH() {
        if (blurH == null) {
            blurH = post("blur_h");
        }
        return blurH;
    }

    static RenderPipeline blurV() {
        if (blurV == null) {
            blurV = post("blur_v");
        }
        return blurV;
    }

    static RenderPipeline blurUp() {
        if (blurUp == null) {
            blurUp = post("blur_up");
        }
        return blurUp;
    }

    private static RenderPipeline post(String name) {
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("aloya", "pipeline/" + name))
                .withVertexShader(Identifier.withDefaultNamespace("core/screentriangle"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("aloya", "core/" + name))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(ColorTargetState.DEFAULT)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .build();
    }

    private static RenderPipeline.Builder guiBase(String name) {
        return guiBase(name, name);
    }

    private static RenderPipeline.Builder guiBase(String name, String vertex) {
        Identifier shader = Identifier.fromNamespaceAndPath("aloya", "core/" + name);
        Identifier vsh = Identifier.fromNamespaceAndPath("aloya", "core/" + vertex);
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("aloya", "pipeline/" + name))
                .withVertexShader(vsh)
                .withFragmentShader(shader)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withPrimitiveTopology(PrimitiveTopology.QUADS);
    }

    private Pipelines() {
    }
}
