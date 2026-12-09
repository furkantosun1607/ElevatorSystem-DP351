package com.elevatorsim.model;

import java.util.Locale;

/** Travel direction of an elevator, or the direction requested by a hall call. */
public enum Direction {
    UP("↑"), DOWN("↓"), IDLE("■");

    private final String symbol;

    Direction(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }

    /** Parses "up"/"u" or "down"/"d" (case-insensitive). */
    public static Direction parse(String text) {
        switch (text.trim().toLowerCase(Locale.ROOT)) {
            case "up": case "u": return UP;
            case "down": case "d": return DOWN;
            default: throw new IllegalArgumentException("Direction must be 'up' or 'down': " + text);
        }
    }
}
