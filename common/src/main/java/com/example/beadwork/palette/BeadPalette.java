package com.example.beadwork.palette;

public final class BeadPalette {
    public static final int SIZE = 16;
    public static final int SHADES = 5;
    public static final int COUNT = SIZE * SHADES;

    private static final String[] NAMES = {
            "white", "orange", "magenta", "light_blue",
            "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue",
            "brown", "green", "red", "black"
    };

    private static final int[] COLORS = {
            0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA,
            0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA,
            0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21
    };

    public static String name(int base) {
        if (base < 0 || base >= NAMES.length) {
            return NAMES[0];
        }
        return NAMES[base];
    }

    public static String shadeSuffix(int shade) {
        return switch (shade) {
            case 0 -> "light2";
            case 1 -> "light1";
            case 3 -> "dark1";
            case 4 -> "dark2";
            default -> "base";
        };
    }

    public static int baseOf(int color) {
        if (color < SIZE) {
            return Math.max(0, color);
        }
        int index = color - SIZE;
        if (index < 0 || index >= SIZE * 4) {
            return 0;
        }
        return index / 4;
    }

    public static int shadeOf(int color) {
        if (color < SIZE) {
            return 2;
        }
        int index = color - SIZE;
        int k = index % 4;
        return k < 2 ? k : k + 1;
    }

    public static int variant(int base, int shade) {
        if (base < 0 || base >= SIZE) {
            return 0;
        }
        if (shade < 0 || shade >= SHADES) {
            shade = 2;
        }
        if (shade == 2) {
            return base;
        }
        int k = shade < 2 ? shade : shade - 1;
        return SIZE + base * 4 + k;
    }

    public static int lighten(int color) {
        int shade = shadeOf(color);
        if (shade <= 0) {
            return color;
        }
        return variant(baseOf(color), shade - 1);
    }

    public static int darken(int color) {
        int shade = shadeOf(color);
        if (shade >= 4) {
            return color;
        }
        return variant(baseOf(color), shade + 1);
    }

    public static String code(int color) {
        int base = baseOf(color);
        int shade = shadeOf(color);
        return String.valueOf((char) ('A' + base)) + (shade + 1);
    }

    public static int color(int index) {
        if (index < 0 || index >= COUNT) {
            return 0xFFFFFF;
        }
        int base = baseOf(index);
        int shade = shadeOf(index);
        int rgb = COLORS[base];
        return switch (shade) {
            case 0 -> mix(rgb, 0xFFFFFF, 0.55F);
            case 1 -> mix(rgb, 0xFFFFFF, 0.30F);
            case 3 -> mix(rgb, 0x000000, 0.25F);
            case 4 -> mix(rgb, 0x000000, 0.45F);
            default -> rgb;
        };
    }

    private static int mix(int rgb, int target, float ratio) {
        int r = mixChannel((rgb >> 16) & 0xFF, (target >> 16) & 0xFF, ratio);
        int g = mixChannel((rgb >> 8) & 0xFF, (target >> 8) & 0xFF, ratio);
        int b = mixChannel(rgb & 0xFF, target & 0xFF, ratio);
        return (r << 16) | (g << 8) | b;
    }

    private static int mixChannel(int from, int to, float ratio) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * ratio)));
    }

    private BeadPalette() {
    }
}
