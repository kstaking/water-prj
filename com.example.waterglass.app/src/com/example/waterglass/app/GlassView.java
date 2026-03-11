package com.example.waterglass.app;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.part.ViewPart;

public class GlassView extends ViewPart {
    public static final String ID = "com.example.waterglass.app.views.glass";

    private GlassCanvas glassCanvas;

    @Override
    public void createPartControl(Composite parent) {
        parent.setLayout(new FillLayout());
        glassCanvas = new GlassCanvas(parent, SWT.DOUBLE_BUFFERED);
    }

    @Override
    public void setFocus() {
        if (glassCanvas != null && !glassCanvas.isDisposed()) {
            glassCanvas.setFocus();
        }
    }

    public void resetGlass() {
        if (glassCanvas != null && !glassCanvas.isDisposed()) {
            glassCanvas.reset();
        }
    }
}
