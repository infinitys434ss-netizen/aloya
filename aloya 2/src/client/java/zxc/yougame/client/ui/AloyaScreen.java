package zxc.yougame.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import zxc.yougame.client.font.MsdfFont;
import zxc.yougame.client.render.BackdropCapture;
import zxc.yougame.client.render.Blur;

/** Заготовка GUI: открывается на Right Shift, внутри размытая панель и поле ввода. */
public final class AloyaScreen extends Screen {
    private static final int PANEL_W = 340, PANEL_H = 240, PANEL_RADIUS = 24, PAD = 14;
    private static final float TITLE_SIZE = 13f;

    private final TextInput search = new TextInput();
    private long last = System.nanoTime();

    public AloyaScreen() {
        super(Component.literal("Aloya"));
        search.placeholder = "Search";
        search.h = 20;
    }

    @Override
    protected void init() {
        BackdropCapture.invalidate();
        search.setFocused(this, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        search.setFocused(this, false);
        super.removed();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        float k = 1f - (float) Math.exp(-dt * 16f);

        float px = Math.round((width - PANEL_W) / 2f);
        float py = Math.round((height - PANEL_H) / 2f);
        search.x = px + PAD;
        search.y = py + 34;
        search.w = PANEL_W - PAD * 2;

        Blur.begin(g);
        Blur.panel(g, px, py, PANEL_W, PANEL_H, PANEL_RADIUS);
        search.renderBackground(g);
        g.nextStratum();
        MsdfFont font = MsdfFont.inter();
        String title = "Aloya";
        font.draw(g, title, px + (PANEL_W - font.width(title, TITLE_SIZE)) / 2f, py + 12, TITLE_SIZE, 0xFFFFFFFF);
        search.renderText(g, font, k);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == InputConstants.KEY_ESCAPE && search.isFocused()) {
            search.setFocused(this, false);
            return true;
        }
        if (search.keyPressed(this, event)) {
            return true;
        }
        if (key == InputConstants.KEY_RSHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return search.charTyped(event) || super.charTyped(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.isLeftMouse() && search.mouseClicked(this, event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
