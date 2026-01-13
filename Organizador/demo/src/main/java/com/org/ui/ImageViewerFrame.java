package com.org.ui;

import com.org.model.ImageItem;
import com.org.storage.FolderStorage;

import javax.swing.*;
import java.awt.*;

public class ImageViewerFrame extends JFrame {

    public ImageViewerFrame(ImageItem img) {
        setTitle(img.name);
        setSize(1000, 600);
        setLayout(new BorderLayout());

        JLabel image = new JLabel(new ImageIcon(img.imageFile));
        image.setHorizontalAlignment(JLabel.CENTER);

        JLabel title = new JLabel(img.name);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        JTextArea notes = new JTextArea(img.notes);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);

        notes.getDocument().addDocumentListener((SimpleDocumentListener) e -> {
            img.notes = notes.getText();
            FolderStorage.save(FolderStorage.load());
        });

        JPanel right = new JPanel(new BorderLayout());
        right.add(title, BorderLayout.NORTH);
        right.add(new JScrollPane(notes), BorderLayout.CENTER);

        add(new JScrollPane(image), BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }
}
