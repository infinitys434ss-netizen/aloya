package zxc.yougame.client.render;

/**
 * Параметры блюра и подкраски. Раньше это были Setting'и из appleui,
 * здесь — обычные статические поля, меняй откуда угодно (конфиг, GUI, команда).
 */
public final class Look {
    /** Сила блюра 0..10. */
    public static int blur = 6;
    /** Обновлять блюр каждые N кадров (1 = каждый кадр). 2-3 почти не заметно глазом, но режет нагрузку в разы. */
    public static int blurInterval = 2;
    /** Затемнение фона 0..100 (%). */
    public static int dim = 0;
    /** Оттенок 0..359. */
    public static int hue = 215;
    /** Сила подкраски оттенком 0..100 (%). */
    public static int tint = 0;

    /** blur 0..10 -> глубина цепочки Dual Kawase (2 = 1/4 разрешения ... 6 = 1/64). */
    private static final int[] BLUR_DEPTH = {2, 2, 3, 3, 3, 4, 4, 4, 5, 5, 6};

    static int blurDepth() {
        return BLUR_DEPTH[Math.max(0, Math.min(BLUR_DEPTH.length - 1, blur))];
    }

    private static int base;

    static {
        refresh();
    }

    static void refresh() {
        int h = Math.round(hue / 360f * 128f) & 127;
        int t = Math.round(Math.max(0, Math.min(100, tint)) / 100f * 63f);
        int d = Math.round(Math.max(0, Math.min(100, dim)) / 100f * 63f);
        base = h << 10 | t << 17 | d << 23;
    }

    static int pack(int radius, float hover) {
        int r = Math.max(0, Math.min(31, radius));
        int h = (int) (Math.max(0f, Math.min(1f, hover)) * 31f + 0.5f);
        return base | r | h << 5;
    }

    private Look() {
    }
}
