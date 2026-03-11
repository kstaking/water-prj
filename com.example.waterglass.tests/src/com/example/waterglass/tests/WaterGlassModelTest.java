package com.example.waterglass.tests;

import com.example.waterglass.core.WaterGlassConfig;
import com.example.waterglass.core.WaterGlassModel;
import junit.framework.TestCase;

public class WaterGlassModelTest extends TestCase {
    public void testIncrementRaisesLevelByConfiguredAmount() {
        WaterGlassModel model = new WaterGlassModel();

        double nextLevel = model.increment();

        assertEquals(WaterGlassConfig.FILL_INCREMENT, nextLevel, 0.0001d);
    }

    public void testIncrementCapsAtMaximum() {
        WaterGlassModel model = new WaterGlassModel();
        model.setFillLevel(0.95d);

        double nextLevel = model.increment();

        assertEquals(WaterGlassConfig.MAX_FILL_LEVEL, nextLevel, 0.0001d);
        assertTrue(model.isFull());
    }

    public void testResetReturnsToEmpty() {
        WaterGlassModel model = new WaterGlassModel();
        model.setFillLevel(0.7d);

        double resetLevel = model.reset();

        assertEquals(WaterGlassConfig.MIN_FILL_LEVEL, resetLevel, 0.0001d);
    }

    public void testSetFillLevelClampsBelowZero() {
        WaterGlassModel model = new WaterGlassModel();

        double nextLevel = model.setFillLevel(-1.0d);

        assertEquals(WaterGlassConfig.MIN_FILL_LEVEL, nextLevel, 0.0001d);
    }
}
