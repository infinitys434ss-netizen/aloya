package zxc.yougame.client.font;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import zxc.yougame.client.mixin.GuiGraphicsExtractorAccessor;
import zxc.yougame.client.render.Draw;
import zxc.yougame.client.render.MsdfTextState;
import java.io.IOException;
import java.io.UncheckedIOException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;

public final class MsdfFont {
    private record Glyph(float x, float y, float w, float h, float xo, float yo, float adv) {
    }

    private static MsdfFont inter;

    public static MsdfFont inter() {
        if (inter == null) {
            inter = new MsdfFont(
                    Identifier.fromNamespaceAndPath("aloya", "msdf/inter_medium.json"),
                    Identifier.fromNamespaceAndPath("aloya", "textures/msdf/inter_medium.png"));
        }
        return inter;
    }

        public static void invalidate() {
        inter = null;
    }

    private final Identifier atlasId;
    private GpuTextureView cachedView;
    private TextureSetup cachedSetup;
    private final Map<Integer, Glyph> glyphs = new HashMap<>();
    private final Map<Long, Float> kerning = new HashMap<>();
    private final float baseSize, lineHeight, atlasW, atlasH;
    public final float pxRange;

    private MsdfFont(Identifier json, Identifier atlas) {
        this.atlasId = atlas;
        try {
            String text = Minecraft.getInstance().getResourceManager().getResourceOrThrow(json).readAllAsString();
            JsonObject o = JsonParser.parseString(text).getAsJsonObject();
            baseSize = o.get("size").getAsFloat();
            lineHeight = o.get("lineHeight").getAsFloat();
            atlasW = o.get("width").getAsFloat();
            atlasH = o.get("height").getAsFloat();
            pxRange = o.get("pxRange").getAsFloat();
            for (var e : o.getAsJsonObject("glyphs").entrySet()) {
                JsonArray a = e.getValue().getAsJsonArray();
                glyphs.put(Integer.parseInt(e.getKey()), new Glyph(a.get(0).getAsFloat(), a.get(1).getAsFloat(),
                        a.get(2).getAsFloat(), a.get(3).getAsFloat(), a.get(4).getAsFloat(), a.get(5).getAsFloat(), a.get(6).getAsFloat()));
            }
            for (var e : o.getAsJsonObject("kerning").entrySet()) {
                String[] p = e.getKey().split(",");
                kerning.put(key(Integer.parseInt(p[0]), Integer.parseInt(p[1])), e.getValue().getAsFloat());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Aloya: cannot load MSDF font " + json, e);
        }
    }

    private static long key(int a, int b) {
        return ((long) a << 32) | (b & 0xFFFFFFFFL);
    }

    public float lineHeight(float size) {
        return lineHeight * size / baseSize;
    }

    private static final int MAX_CACHED_PER_SIZE = 2048;

    private static final class SizeCache {
        final float size;
        final HashMap<String, MsdfTextState.Layout> map = new HashMap<>();

        SizeCache(float size) {
            this.size = size;
        }
    }

    private final List<SizeCache> caches = new ArrayList<>(4);

    private MsdfTextState.Layout layout(String text, float size) {
        SizeCache sc = null;
        for (int i = 0, n = caches.size(); i < n; i++) {
            SizeCache c = caches.get(i);
            if (c.size == size) {
                sc = c;
                break;
            }
        }
        if (sc == null) {
            sc = new SizeCache(size);
            caches.add(sc);
        }
        MsdfTextState.Layout l = sc.map.get(text);
        if (l == null) {
            l = build(text, size);
            if (sc.map.size() >= MAX_CACHED_PER_SIZE) {
                sc.map.clear();
            }
            sc.map.put(text, l);
        }
        return l;
    }

    private MsdfTextState.Layout build(String text, float size) {
        float s = size / baseSize;
        float[] q = new float[text.length() * 8];
        int n = 0;
        int prev = -1;
        float cx = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            Glyph gl = glyphs.get(cp);
            if (gl == null) {
                continue;
            }
            if (prev >= 0) {
                cx += kerning.getOrDefault(key(prev, cp), 0f) * s;
            }
            prev = cp;
            if (gl.w > 0) {
                float x0 = cx + gl.xo * s, y0 = gl.yo * s;
                int o = n++ * 8;
                q[o] = x0;
                q[o + 1] = y0;
                q[o + 2] = x0 + gl.w * s;
                q[o + 3] = y0 + gl.h * s;
                q[o + 4] = gl.x / atlasW;
                q[o + 5] = gl.y / atlasH;
                q[o + 6] = (gl.x + gl.w) / atlasW;
                q[o + 7] = (gl.y + gl.h) / atlasH;
            }
            cx += gl.adv * s;
        }
        return new MsdfTextState.Layout(Arrays.copyOf(q, n * 8), n, cx);
    }

    public float width(String text, float size) {
        return layout(text, size).width;
    }

    public void draw(GuiGraphicsExtractor g, String text, float x, float y, float size, int argb) {
        draw(g, text, x, y, size, argb, null);
    }

    public void draw(GuiGraphicsExtractor g, String text, float x, float y, float size, int argb, ScreenRectangle clip) {
        MsdfTextState.Layout l = layout(text, size);
        if (l.count == 0) {
            return;
        }
        TextureHandle atlas = Minecraft.getInstance().getTextureManager().getTexture(atlasId);
        GpuTextureView view = atlas.textureView();
        if (cachedSetup == null || view != cachedView) {
            cachedView = view;
            cachedSetup = TextureSetup.singleTexture(view, atlas.sampler());
        }
        MsdfTextState state = new MsdfTextState(cachedSetup, Draw.pose(g), l, x, y, argb, clip);
        if (state.isCulled()) {
            return;
        }
        ((GuiGraphicsExtractorAccessor) g).aloya$guiRenderState().addGuiElement(state);
    }
}
