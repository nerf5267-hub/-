package dev.swap.utility;

public enum SpeedMode {
    VERY_SLOW("НЕВЪЕБИЧЕСКИ_МЕДЛЕННО", 0.25),
    NORMAL("НАВАЛЬНО", 1.35),
    VERY_FAST("НЕВЪЕБИЧЕСКИ_БЫСТРО", 2.4);

    public final String label;
    public final double multiplier;

    SpeedMode(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public SpeedMode next() {
        SpeedMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
