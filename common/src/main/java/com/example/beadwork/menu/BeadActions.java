package com.example.beadwork.menu;

public final class BeadActions {
    public static final int PICK_TOOL = 0;
    public static final int PICK_COLOR = 1;
    public static final int GRID_LEFT_CLICK = 2;
    public static final int RIGHT_CLICK = 3;
    public static final int SHIFT_RIGHT_CLICK = 4;
    public static final int FINISH = 5;
    public static final int DEPOSIT = 6;
    public static final int CLEAR_BOARD = 7;
    public static final int PICK_COLOR_FILL = 8;
    public static final int SET_DEFAULT_SHADE = 9;

    public static int pack(int action, int first, int second) {
        return (action << 16) | ((first & 0xFF) << 8) | (second & 0xFF);
    }

    public static int action(int id) {
        return (id >>> 16) & 0xFF;
    }

    public static int first(int id) {
        return (id >>> 8) & 0xFF;
    }

    public static int second(int id) {
        return id & 0xFF;
    }

    private BeadActions() {
    }
}
