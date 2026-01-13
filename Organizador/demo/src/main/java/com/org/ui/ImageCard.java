package com.org.ui;

import com.org.model.ImageItem;
import java.awt.datatransfer.Transferable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ImageCard extends JPanel {

    private Point dragStart; // ✅ campo da classe


    public ImageCard(ImageItem img, Runnable open) {
        setPreferredSize(new Dimension(160, 180));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setBackground(Color.WHITE);

        JLabel image = new JLabel();
        image.setHorizontalAlignment(JLabel.CENTER);
        image.setIcon(new ImageIcon(
            new ImageIcon(img.imageFile)
                .getImage()
                .getScaledInstance(140, 120, Image.SCALE_SMOOTH)
        ));

        JLabel name = new JLabel(img.name, JLabel.CENTER);

        add(image, BorderLayout.CENTER);
        add(name, BorderLayout.SOUTH);

       setTransferHandler(new TransferHandler() {
    @Override
    protected Transferable createTransferable(JComponent c) {
        return new ExplorerTransferable(img);
    }

    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }
});
addMouseListener(new MouseAdapter() {

    @Override
    public void mousePressed(MouseEvent e) {
        dragStart = e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        dragStart = null;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
            open.run();
        }
    }
});

addMouseMotionListener(new MouseAdapter() {
    @Override
    public void mouseDragged(MouseEvent e) {
        if (dragStart == null) return;

        int dx = Math.abs(e.getX() - dragStart.x);
        int dy = Math.abs(e.getY() - dragStart.y);

        if (dx > 5 || dy > 5) {
            getTransferHandler().exportAsDrag(
                ImageCard.this, e, TransferHandler.MOVE
            );
            dragStart = null;
        }
    }
});
    }

}