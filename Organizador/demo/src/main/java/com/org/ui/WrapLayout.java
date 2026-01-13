package com.org.ui;

import java.awt.*;
import javax.swing.*;

public class WrapLayout extends FlowLayout {

    public WrapLayout() {
        super(LEFT);
    }

    public Dimension preferredLayoutSize(Container target) {
        synchronized (target.getTreeLock()) {
            int width = target.getWidth() > 0 ? target.getWidth() : 800;
            int x = 0, y = getVgap(), rowHeight = 0;

            for (Component c : target.getComponents()) {
                Dimension d = c.getPreferredSize();
                if (x + d.width > width) {
                    x = 0;
                    y += rowHeight + getVgap();
                    rowHeight = 0;
                }
                x += d.width + getHgap();
                rowHeight = Math.max(rowHeight, d.height);
            }
            return new Dimension(width, y + rowHeight);
        }
    }
}
