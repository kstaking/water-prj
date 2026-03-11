package com.example.waterglass.app;

import com.example.waterglass.core.WaterGlassConfig;
import com.example.waterglass.core.WaterGlassModel;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;

public class GlassCanvas extends Canvas {
    private static final int PADDING = 48;
    private static final int STEM_HEIGHT = 72;
    private static final int FOOT_HEIGHT = 20;
    private static final int WALL_THICKNESS = 6;
    private static final int ARC = 26;

    private final WaterGlassModel model = new WaterGlassModel();
    private double displayLevel;
    private Animation animation;

    public GlassCanvas(Composite parent, int style) {
        super(parent, style);
        setBackground(parent.getDisplay().getSystemColor(SWT.COLOR_WHITE));
        addPaintListener(new GlassPainter());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseDown(MouseEvent event) {
                if (isInsideBowl(event.x, event.y)) {
                    animateTo(model.increment());
                }
            }
        });
    }

    public double getFillLevel() {
        return model.getFillLevel();
    }

    public void setFillLevel(double level) {
        cancelAnimation();
        model.setFillLevel(level);
        displayLevel = model.getFillLevel();
        redraw();
    }

    public void reset() {
        animateTo(model.reset());
    }

    private void animateTo(double targetLevel) {
        cancelAnimation();

        double startLevel = displayLevel;
        double delta = targetLevel - startLevel;
        if (Math.abs(delta) < 0.0001d) {
            displayLevel = targetLevel;
            redraw();
            return;
        }

        int frameCount = Math.max(1, WaterGlassConfig.ANIMATION_DURATION_MS / WaterGlassConfig.ANIMATION_FRAME_MS);
        animation = new Animation(startLevel, targetLevel, delta / frameCount, frameCount);
        scheduleNextFrame();
    }

    private void scheduleNextFrame() {
        Display display = getDisplay();
        display.timerExec(WaterGlassConfig.ANIMATION_FRAME_MS, () -> {
            if (isDisposed() || animation == null) {
                return;
            }

            animation.frame++;
            if (animation.frame >= animation.frameCount) {
                displayLevel = animation.targetLevel;
                animation = null;
            } else {
                displayLevel = animation.startLevel + (animation.frame * animation.step);
            }
            redraw();

            if (animation != null) {
                scheduleNextFrame();
            }
        });
    }

    private void cancelAnimation() {
        animation = null;
    }

    private boolean isInsideBowl(int x, int y) {
        Rectangle bowl = computeBowlBounds();
        return bowl.contains(x, y);
    }

    private Rectangle computeBowlBounds() {
        Rectangle area = getClientArea();
        int width = Math.max(160, area.width - (PADDING * 2));
        int height = Math.max(260, area.height - (PADDING * 2) - STEM_HEIGHT - FOOT_HEIGHT);
        int bowlWidth = Math.min(width, 240);
        int bowlHeight = Math.min(height, 360);
        int x = area.x + (area.width - bowlWidth) / 2;
        int y = area.y + PADDING;
        return new Rectangle(x, y, bowlWidth, bowlHeight);
    }

    @Override
    public Point computeSize(int wHint, int hHint, boolean changed) {
        int width = wHint == SWT.DEFAULT ? 420 : wHint;
        int height = hHint == SWT.DEFAULT ? 640 : hHint;
        return new Point(width, height);
    }

    private final class GlassPainter implements PaintListener {
        @Override
        public void paintControl(PaintEvent event) {
            GC gc = event.gc;
            gc.setAntialias(SWT.ON);
            gc.setTextAntialias(SWT.ON);

            Rectangle area = getClientArea();
            gc.setBackground(getDisplay().getSystemColor(SWT.COLOR_WHITE));
            gc.fillRectangle(area);

            Rectangle bowl = computeBowlBounds();
            int stemX = bowl.x + (bowl.width / 2) - 10;
            int stemY = bowl.y + bowl.height;
            int footY = stemY + STEM_HEIGHT;

            drawWater(gc, bowl);
            drawGlass(gc, bowl, stemX, stemY, footY);
            drawLabels(gc, area);
        }

        private void drawWater(GC gc, Rectangle bowl) {
            int innerX = bowl.x + WALL_THICKNESS;
            int innerY = bowl.y + WALL_THICKNESS;
            int innerWidth = bowl.width - (WALL_THICKNESS * 2);
            int innerHeight = bowl.height - (WALL_THICKNESS * 2);
            int waterHeight = (int) Math.round(innerHeight * displayLevel);

            if (waterHeight <= 0) {
                return;
            }

            Color waterColor = new Color(getDisplay(), 76, 169, 255);
            Color foamColor = new Color(getDisplay(), 197, 231, 255);
            try {
                int waterY = innerY + innerHeight - waterHeight;
                gc.setBackground(waterColor);
                gc.fillRoundRectangle(innerX, waterY, innerWidth, waterHeight, ARC, ARC);

                int waveHeight = Math.min(16, Math.max(8, innerHeight / 18));
                gc.setBackground(foamColor);
                gc.fillOval(innerX + 8, waterY - waveHeight / 2, innerWidth - 16, waveHeight);
            } finally {
                waterColor.dispose();
                foamColor.dispose();
            }
        }

        private void drawGlass(GC gc, Rectangle bowl, int stemX, int stemY, int footY) {
            Color glassLine = new Color(getDisplay(), 90, 121, 150);
            Color glassHighlight = new Color(getDisplay(), 221, 240, 255);
            try {
                gc.setForeground(glassLine);
                gc.setLineWidth(WALL_THICKNESS);
                gc.drawRoundRectangle(bowl.x, bowl.y, bowl.width, bowl.height, ARC, ARC);

                gc.drawLine(stemX, stemY, stemX, footY);
                gc.drawLine(stemX + 20, stemY, stemX + 20, footY);
                gc.drawRoundRectangle(stemX - 36, footY, 92, FOOT_HEIGHT, FOOT_HEIGHT, FOOT_HEIGHT);

                gc.setForeground(glassHighlight);
                gc.setLineWidth(2);
                gc.drawLine(bowl.x + 24, bowl.y + 28, bowl.x + 24, bowl.y + bowl.height - 28);
            } finally {
                glassLine.dispose();
                glassHighlight.dispose();
            }
        }

        private void drawLabels(GC gc, Rectangle area) {
            String title = "Click the glass to add water";
            String status = String.format("Fill level: %d%%", (int) Math.round(displayLevel * 100));

            gc.setForeground(getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
            Point titleExtent = gc.textExtent(title);
            gc.drawText(title, (area.width - titleExtent.x) / 2, area.height - 92, true);

            Point statusExtent = gc.textExtent(status);
            gc.drawText(status, (area.width - statusExtent.x) / 2, area.height - 60, true);
        }
    }

    private static final class Animation {
        private final double startLevel;
        private final double targetLevel;
        private final double step;
        private final int frameCount;
        private int frame;

        private Animation(double startLevel, double targetLevel, double step, int frameCount) {
            this.startLevel = startLevel;
            this.targetLevel = targetLevel;
            this.step = step;
            this.frameCount = frameCount;
        }
    }
}
