package com.example.waterglass.app;

import org.eclipse.jface.action.Action;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;

public class ResetGlassAction extends Action {
    public static final String ID = "com.example.waterglass.app.reset";

    private final IWorkbenchWindow window;

    public ResetGlassAction(IWorkbenchWindow window) {
        super("Reset");
        this.window = window;
        setId(ID);
        setActionDefinitionId(ID);
        setToolTipText("Empty the glass");
    }

    @Override
    public void run() {
        if (window == null || window.getActivePage() == null) {
            return;
        }

        IWorkbenchPage page = window.getActivePage();
        try {
            GlassView view = (GlassView) page.showView(GlassView.ID);
            view.resetGlass();
        } catch (PartInitException e) {
            throw new IllegalStateException("Unable to open the glass view", e);
        }
    }
}
