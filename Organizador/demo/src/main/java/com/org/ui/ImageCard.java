package com.org.ui;

import com.org.model.ImageItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ImageCard extends JPanel {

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

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    open.run();
            }
        });
    }
}
