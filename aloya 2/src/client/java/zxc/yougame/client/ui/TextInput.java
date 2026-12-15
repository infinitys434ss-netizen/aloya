package zxc.yougame.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import zxc.yougame.client.font.MsdfFont;
import zxc.yougame.client.render.Blur;
import zxc.yougame.client.render.Draw;

/**
 * Однострочное поле ввода (из поиска appleui): фокус, каретка, Backspace / Ctrl+Backspace,
 * Ctrl+V, Enter снимает фокус, прокрутка текста при переполнении.
 *
 * Порядок отрисовки в экране:
 *   Blur.begin(g); field.renderBackground(g); g.nextStratum(); field.renderText(g, font, k);
 */
public final class TextInput {
    private static final int KEY_ENTER = 257, KEY_KP_ENTER = 335;
    private static final float CARET_GAP = 3f;

    public float x, y, w, h;
    public float textSize = 9.5f;
    public String placeholder = "";
    public int maxLength = 24;
    public Runnable onChange = () -> {};

    private final StringBuilder text = new StringBuilder();
    private boolean focused;
    private float focusAnim;

    public String get() {
        return text.toString();
    }

    public void set(String s) {
        text.setLength(0);
        text.append(s, 0, Math.min(s.length(), maxLength));
        onChange.run();
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(Screen owner, boolean on) {
        if (focused != on) {
            focused = on;
            Minecraft.getInstance().onTextInputFocusChange(owner, on);
        }
    }

    public boolean contains(double px, double py) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    /** Клик ЛКМ: фокус, если попали в поле. Возвращает true, если поле теперь в фокусе. */
    public boolean mouseClicked(Screen owner, double mx, double my) {
        setFocused(owner, contains(mx, my));
        return focused;
    }

    /** Escape/Enter обрабатываются снаружи/здесь. true — клавиша поглощена полем. */
    public boolean keyPressed(Screen owner, KeyEvent event) {
        if (!focused) {
            return false;
        }
        int key = event.key();
        if (key == KEY_ENTER || key == KEY_KP_ENTER) {
            setFocused(owner, false);
            return true;
        }
        if (key == InputConstants.KEY_BACKSPACE) {
            boolean shortcut = event.hasControlDown() || event.hasControlDownWithQuirk();
            if (shortcut) {
                text.setLength(0);
            } else if (text.length() > 0) {
                text.setLength(text.offsetByCodePoints(text.length(), -1));
            }
            onChange.run();
            return true;
        }
        if (event.isPaste()) {
            String clip = Minecraft.getInstance().keyboardHandler.getClipboard();
            for (int i = 0; i < clip.length() && text.length() < maxLength; ) {
                int cp = clip.codePointAt(i);
                i += Character.charCount(cp);
                if (cp >= 32 && cp != 127) {
                    text.appendCodePoint(cp);
                }
            }
            onChange.run();
            return true;
        }
        return false;
    }

    public boolean charTyped(CharacterEvent event) {
        if (!focused) {
            return false;
        }
        int cp = event.codepoint();
        if (cp >= 32 && cp != 127 && text.length() < maxLength) {
            text.appendCodePoint(cp);
            onChange.run();
        }
        return true;
    }

    /** Размытая подложка поля. Вызывать после Blur.begin(g). */
    public void renderBackground(GuiGraphicsExtractor g) {
        Blur.panel(g, x, y, w, h, (int) (h / 2));
    }

    /** Текст, плейсхолдер и каретка. Вызывать после g.nextStratum(). k — коэффициент сглаживания анимации (0..1). */
    public void renderText(GuiGraphicsExtractor g, MsdfFont font, float k) {
        focusAnim += ((focused ? 1f : 0f) - focusAnim) * k;
        String s = text.toString();
        float caretX0 = x + 8f;
        float textX = caretX0 + CARET_GAP;
        float textW = w - 16f - CARET_GAP;
        float qw = font.width(s, textSize);
        float off = Math.max(0f, qw - textW + 2f);
        float textY = y + (h - font.lineHeight(textSize)) / 2f - 0.5f;

        if (focused && (System.currentTimeMillis() / 530) % 2 == 0) {
            float cx = s.isEmpty() ? caretX0 : textX + qw - off + 1f;
            Draw.rect(g, Math.round(cx), Math.round(textY + textSize * 0.17f), 1f, Math.round(textSize * 0.95f), argb(0xFFFFFF, 0.9f), null);
        }
        ScreenRectangle clip = new ScreenRectangle(Math.round(textX), Math.round(y), Math.round(textW), Math.round(h));
        if (s.isEmpty()) {
            font.draw(g, placeholder, textX, textY, textSize, argb(0xFFFFFF, 0.38f + 0.14f * focusAnim), clip);
        } else {
            font.draw(g, s, textX - off, textY, textSize, 0xFFFFFFFF, clip);
        }
    }

    private static int argb(int rgb, float a) {
        return (Math.round(Math.max(0f, Math.min(1f, a)) * 255f) << 24) | (rgb & 0xFFFFFF);
    }
}
