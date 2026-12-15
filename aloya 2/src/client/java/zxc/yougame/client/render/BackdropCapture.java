package zxc.yougame.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPassLayouts;

/**
 * Блюр: Dual Kawase вниз (1/2, 1/4, ...), гауссиан на самом маленьком уровне и тент-апсэмпл обратно до 1/4 разрешения.
 * Почти вся работа идёт на крошечных текстурах, поэтому стоит копейки,
 * а результат гладкий (билинейный апсэмпл с тент-фильтром), без мерцания и блочности.
 * Выполняется только в кадрах, где GUI запросил блюр.
 */
public final class BackdropCapture {
    private static final int MAX_DEPTH = 6;
    /** Итоговая текстура живёт на 1/4 разрешения: дальше её растягивает билинейка, а блюр уже очень мягкий. */
    private static final int RESULT_LEVEL = 2;

    public static boolean requested;

    private static final TextureTarget[] down = new TextureTarget[MAX_DEPTH + 1];
    private static final TextureTarget[] up = new TextureTarget[MAX_DEPTH + 1];
    private static TextureSetup cachedSetup;
    private static TextureTarget cachedFor;
    private static int width = -1, height = -1;
    private static int depth = 5;
    private static boolean fresh;
    private static int tick;

    public static void configure() {
        Look.refresh();
        int d = Math.max(RESULT_LEVEL, Math.min(MAX_DEPTH, Look.blurDepth()));
        if (d != depth) {
            depth = d;
            fresh = false;
        }
    }

    private static void ensureSize(int w, int h) {
        if (w == width && h == height) {
            return;
        }
        for (int i = 0; i <= MAX_DEPTH; i++) {
            if (down[i] != null) {
                down[i].destroyBuffers();
                down[i] = null;
            }
            if (up[i] != null) {
                up[i].destroyBuffers();
                up[i] = null;
            }
        }
        cachedSetup = null;
        cachedFor = null;
        fresh = false;
        width = w;
        height = h;
    }

    private static TextureTarget target(TextureTarget[] set, int level, String name) {
        if (set[level] == null) {
            int sw = Math.max(1, width >> level);
            int sh = Math.max(1, height >> level);
            set[level] = new TextureTarget(name + level, sw, sh, GpuFormat.RGBA8_UNORM, null);
        }
        return set[level];
    }

    private static TextureTarget result() {
        return depth == RESULT_LEVEL ? target(down, RESULT_LEVEL, "aloya/blur_d") : target(up, RESULT_LEVEL, "aloya/blur_u");
    }

    /** Сбросить кэш (вызывать при открытии экрана), чтобы первый кадр не показал старый блюр. */
    public static void invalidate() {
        fresh = false;
    }

    public static TextureSetup prepareBlurred() {
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        ensureSize(main.width, main.height);
        TextureTarget r = result();
        if (cachedFor != r) {
            GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            cachedSetup = TextureSetup.singleTexture(r.getColorTextureView(), sampler);
            cachedFor = r;
        }
        return cachedSetup;
    }

    public static TextureSetup prepare() {
        return prepareBlurred();
    }

    public static void render(RenderTarget main) {
        ensureSize(main.width, main.height);
        if (fresh && ++tick < Look.blurInterval) {
            return;
        }
        tick = 0;

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);

        GpuTextureView src = main.getColorTextureView();
        for (int level = 1; level <= depth; level++) {
            TextureTarget dst = target(down, level, "aloya/blur_d");
            pass(encoder, sampler, Pipelines.blurDown(), dst, src);
            src = dst.getColorTextureView();
        }
        TextureTarget ga = target(down, depth, "aloya/blur_d");
        TextureTarget gb = target(up, depth, "aloya/blur_u");
        pass(encoder, sampler, Pipelines.blurH(), gb, ga.getColorTextureView());
        pass(encoder, sampler, Pipelines.blurV(), ga, gb.getColorTextureView());
        src = ga.getColorTextureView();
        for (int level = depth - 1; level >= RESULT_LEVEL; level--) {
            TextureTarget dst = target(up, level, "aloya/blur_u");
            pass(encoder, sampler, Pipelines.blurUp(), dst, src);
            src = dst.getColorTextureView();
        }
        fresh = true;
    }

    private static void pass(CommandEncoder encoder, GpuSampler sampler, RenderPipeline pipeline, TextureTarget dst, GpuTextureView src) {
        try (RenderPass rp = encoder.createRenderPass(() -> "aloya blur", RenderPassLayouts.COLOR_ONLY, dst.getColorTextureView(), new GpuTextureView[0])) {
            rp.setPipeline(RenderSystem.getCompiledPipeline(pipeline, rp.activeSubpass()));
            RenderSystem.bindDefaultUniforms(rp);
            rp.setUniform("Sampler0", src, sampler);
            rp.draw(3, 1, 0, 0);
        }
    }

    private BackdropCapture() {
    }
}
