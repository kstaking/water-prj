package com.example.waterglass.core;

public final class WaterGlassModel {
    private double fillLevel;

    public double getFillLevel() {
        return fillLevel;
    }

    public boolean isFull() {
        return fillLevel >= WaterGlassConfig.MAX_FILL_LEVEL;
    }

    public double increment() {
        return setFillLevel(fillLevel + WaterGlassConfig.FILL_INCREMENT);
    }

    public double reset() {
        fillLevel = WaterGlassConfig.MIN_FILL_LEVEL;
        return fillLevel;
    }

    public double setFillLevel(double nextLevel) {
        fillLevel = clamp(nextLevel);
        return fillLevel;
    }

    private static double clamp(double value) {
        if (value < WaterGlassConfig.MIN_FILL_LEVEL) {
            return WaterGlassConfig.MIN_FILL_LEVEL;
        }
        if (value > WaterGlassConfig.MAX_FILL_LEVEL) {
            return WaterGlassConfig.MAX_FILL_LEVEL;
        }
        return value;
    }
}
