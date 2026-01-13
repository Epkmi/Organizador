package com.org.ui;

import com.org.model.Folder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FolderCard extends JPanel {

    public FolderCard(Folder folder,
                      Runnable open,
                      Runnable rename,
                      Runnable delete,
                      Runnable image) {

        setPreferredSize(new Dimension(160, 180));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setBackground(Color.WHITE);
        setTransferHandler(new ImageDropHandler(folder, this::revalidate));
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
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e))
                    menu.show(FolderCard.this, e.getX(), e.getY());

                if (e.getClickCount() == 2)
                    open.run();
            }
        })
;
    }
}
