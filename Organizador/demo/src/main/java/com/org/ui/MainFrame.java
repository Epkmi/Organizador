package com.org.ui;

import com.org.model.Folder;
import com.org.model.ImageItem;
import com.org.storage.FolderStorage;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Stack;

public class MainFrame extends JFrame {

    private final JPanel grid = new JPanel(new WrapLayout());
    private final Folder root;
    private Folder current;
    private final Stack<Folder> history = new Stack<>();

    public MainFrame() {
        root = FolderStorage.load();
        current = root;

        JButton back = new JButton("<");
        back.addActionListener(e -> goBack());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(back);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(grid), BorderLayout.CENTER);

        refresh();

        setTitle("Organizador");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void refresh() {
        grid.removeAll();

        for (Folder f : current.children) {
            grid.add(new FolderCard(
                f,
                () -> open(f),
                () -> rename(f),
                () -> delete(f),
                () -> image(f)
            ));
        }

for (ImageItem img : current.images) {
    grid.add(new ImageCard(
        img,
        () -> new ImageViewerFrame(img).setVisible(true)
    ));
}


        JButton add = new JButton("+");
        add.setPreferredSize(new Dimension(160, 180));
        add.addActionListener(e -> create());
        grid.add(add);

        grid.revalidate();
        grid.repaint();
    }

    private void create() {
        JTextField name = new JTextField();
        JTextArea desc = new JTextArea(5, 20);

        if (JOptionPane.showConfirmDialog(this,
                new Object[]{"Nome:", name, "Descrição:", new JScrollPane(desc)},
                "Nova Pasta", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        current.children.add(new Folder(name.getText(), desc.getText()));
        FolderStorage.save(root);
        refresh();
    }

    private void open(Folder f) {
        history.push(current);
        current = f;
        refresh();
    }

    private void goBack() {
        if (!history.isEmpty()) {
            current = history.pop();
            refresh();
        }
    }

    private void rename(Folder f) {
        String n = JOptionPane.showInputDialog(this, "Novo nome", f.name);
        if (n != null && !n.isBlank()) {
            f.name = n;
            FolderStorage.save(root);
            refresh();
        }
    }

    private void delete(Folder f) {
        current.children.remove(f);
        FolderStorage.save(root);
        refresh();
    }

    private void image(Folder f) {
        JFileChooser ch = new JFileChooser();
        if (ch.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            Path dest = FolderStorage.IMAGES.resolve(f.id + ".png");
            Files.copy(ch.getSelectedFile().toPath(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            f.imageFile = dest.toString();
            FolderStorage.save(root);
            refresh();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void addImage() {
    JFileChooser ch = new JFileChooser();
    if (ch.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

    try {
        Path dest = FolderStorage.IMAGES.resolve(
            System.currentTimeMillis() + ".png"
        );

        Files.copy(ch.getSelectedFile().toPath(), dest);
        ImageItem img = new ImageItem(
            ch.getSelectedFile().getName(),
            dest.toString()
        );

        current.images.add(img);
        FolderStorage.save(root);
        refresh();

    } catch (Exception e) {
        e.printStackTrace();
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
