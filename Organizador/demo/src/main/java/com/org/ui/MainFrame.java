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
private ImageItem currentImage = null;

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
        setLocationRelativeTo(null);
    }

    private void refresh() {
    grid.removeAll();

    if (currentImage != null) {
        showImageView();
    } else {
        showFolderView();
    }

    grid.revalidate();
    grid.repaint();
}

    /* =======================
       AÇÕES
       ======================= */

    private void createFolder() {
        JTextField name = new JTextField();
        JTextArea desc = new JTextArea(5, 20);

        int res = JOptionPane.showConfirmDialog(
            this,
            new Object[]{"Nome:", name, "Descrição:", new JScrollPane(desc)},
            "Nova Pasta",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (res != JOptionPane.OK_OPTION) return;

        current.children.add(new Folder(name.getText(), desc.getText()));
        FolderStorage.save(root);
        refresh();
    }

    private void addImage() {
        JFileChooser ch = new JFileChooser();
        if (ch.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        JTextField name = new JTextField(ch.getSelectedFile().getName());
        JTextArea notes = new JTextArea(5, 20);

        int res = JOptionPane.showConfirmDialog(
            this,
            new Object[]{
                "Nome da imagem:", name,
                "Descrição:", new JScrollPane(notes)
            },
            "Adicionar imagem",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (res != JOptionPane.OK_OPTION) return;

        try {
            Path dest = FolderStorage.IMAGES.resolve(
                System.currentTimeMillis() + ".png"
            );

            Files.copy(
                ch.getSelectedFile().toPath(),
                dest,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            ImageItem img = new ImageItem(
                name.getText(),
                dest.toString()
            );

            img.notes = notes.getText();

            current.images.add(img);
            FolderStorage.save(root);
            refresh();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erro ao adicionar imagem",
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void open(Folder f) {
        history.push(current);
        current = f;
        refresh();
    }

private void goBack() {
    if (currentImage != null) {
        currentImage = null;
        refresh();
        return;
    }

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
            Files.copy(
                ch.getSelectedFile().toPath(),
                dest,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            f.imageFile = dest.toString();
            FolderStorage.save(root);
            refresh();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void showImageView() {
    grid.setLayout(new BorderLayout());

    JLabel image = new JLabel(new ImageIcon(currentImage.imageFile));
    image.setHorizontalAlignment(JLabel.CENTER);

    JTextArea notes = new JTextArea(currentImage.notes);
    notes.setLineWrap(true);
    notes.setWrapStyleWord(true);

    notes.getDocument().addDocumentListener((SimpleDocumentListener) e -> {
        currentImage.notes = notes.getText();
        FolderStorage.save(root);
    });

    JScrollPane imageScroll = new JScrollPane(image);
    JScrollPane notesScroll = new JScrollPane(notes);

    JSplitPane split = new JSplitPane(
        JSplitPane.HORIZONTAL_SPLIT,
        imageScroll,
        notesScroll
    );
    split.setResizeWeight(0.7);

    grid.add(split, BorderLayout.CENTER);
}
private void showFolderView() {
    grid.setLayout(new WrapLayout());

    // PASTAS
    for (Folder f : current.children) {

        FolderCard card = new FolderCard(
            f,
            () -> open(f),
            () -> rename(f),
            () -> delete(f),
            () -> image(f)
        );

        card.setTransferHandler(
            new FolderDropHandler(f, root, this::refresh)
        );

        grid.add(card);
    }

    // IMAGENS
    for (ImageItem img : current.images) {
        grid.add(new ImageCard(
            img,
            () -> openImage(img)
        ));
    }

    // BOTÕES
    JButton addFolder = new JButton("+");
    addFolder.setPreferredSize(new Dimension(160, 180));
    addFolder.addActionListener(e -> createFolder());
    grid.add(addFolder);

    JButton addImage = new JButton("🖼");
    addImage.setPreferredSize(new Dimension(160, 180));
    addImage.addActionListener(e -> addImage());
    grid.add(addImage);
}

private void openImage(ImageItem img) {
    currentImage = img;
    refresh();
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new MainFrame().setVisible(true)
        );
    }
}
