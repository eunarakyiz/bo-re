package com.mycompany.project;

import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

/**
 * Redirects every repaint request anywhere in the app to a full repaint of
 * its top-level window's content pane.
 * <p>
 * The main window is per-pixel translucent (needed for the rounded
 * corners), and Swing's normal "only repaint the dirty rectangle"
 * optimization causes visible ghosting on translucent windows — hovering
 * one button, for example, repaints only that button's small region
 * without properly re-compositing the transparent layers underneath, so
 * other components appear to flicker or vanish.
 * <p>
 * Forcing every repaint to cover the whole window avoids that. It costs a
 * little painting efficiency, which is not noticeable for a UI this size.
 */
public class TranslucentSafeRepaintManager extends RepaintManager {

    @Override
    public void addDirtyRegion(JComponent c, int x, int y, int w, int h) {
        Window window = SwingUtilities.getWindowAncestor(c);
        if (window instanceof JFrame) {
            JComponent root = (JComponent) ((JFrame) window).getContentPane();
            super.addDirtyRegion(root, 0, 0, root.getWidth(), root.getHeight());
        } else {
            super.addDirtyRegion(c, x, y, w, h);
        }
    }
}