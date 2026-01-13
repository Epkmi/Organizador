package com.org.ui;

import com.org.model.Folder;
import java.awt.datatransfer.Transferable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FolderCard extends JPanel {

        private Point dragStart;

    public FolderCard(Folder folder,
                      Runnable open,
                      Runnable rename,
                      Runnable delete,
                      Runnable image) {

        setPreferredSize(new Dimension(160, 180));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setBackground(Color.WHITE);
setTransferHandler(new TransferHandler() {
    @Override
    protected Transferable createTransferable(JComponent c) {
        return new ExplorerTransferable(folder);
    }

    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }
});
        JLabel img = new JLabel();
        img.setHorizontalAlignment(JLabel.CENTER);

        if (folder.imageFile != null) {
            img.setIcon(new ImageIcon(
                new ImageIcon(folder.imageFile)
                    .getImage().getScaledInstance(140, 120, Image.SCALE_SMOOTH)
            ));
        }

        JLabel name = new JLabel(folder.name, JLabel.CENTER);

        add(img, BorderLayout.CENTER);
        add(name, BorderLayout.SOUTH);

        JPopupMenu menu = new JPopupMenu();
        JMenuItem ren = new JMenuItem("Renomear");
        JMenuItem del = new JMenuItem("Excluir");
        JMenuItem imgItem = new JMenuItem("Imagem");

        ren.addActionListener(e -> rename.run());
        del.addActionListener(e -> delete.run());
        imgItem.addActionListener(e -> image.run());

        menu.add(ren);
        menu.add(imgItem);
        menu.add(del);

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

        if (SwingUtilities.isRightMouseButton(e)) {
            menu.show(FolderCard.this, e.getX(), e.getY());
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
                FolderCard.this, e, TransferHandler.MOVE
            );
            dragStart = null;
        }
    }
});
    }

}