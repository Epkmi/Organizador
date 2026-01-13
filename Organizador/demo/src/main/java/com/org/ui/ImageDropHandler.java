package com.org.ui;

import com.org.model.Folder;
import com.org.storage.FolderStorage;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Image;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


public class ImageDropHandler extends TransferHandler {

    private final Folder folder;
    private final Runnable onSuccess;

    public ImageDropHandler(Folder folder, Runnable onSuccess) {
        this.folder = folder;
        this.onSuccess = onSuccess;
    }

    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)
            || support.isDataFlavorSupported(DataFlavor.stringFlavor)
            || support.isDataFlavorSupported(DataFlavor.imageFlavor);
    }

    @Override
    public boolean importData(TransferSupport support) {
        try {
            Path dest = FolderStorage.IMAGES.resolve(folder.id + ".png");

            if (support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                List<File> files = (List<File>)
                    support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);

                Files.copy(files.get(0).toPath(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            else if (support.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String data = (String)
                    support.getTransferable().getTransferData(DataFlavor.stringFlavor);

                if (data.startsWith("http")) {
                    BufferedImage img = ImageIO.read(new URL(data.trim()));
                    ImageIO.write(img, "png", dest.toFile());
                }
            }

            else if (support.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                Image img = (Image)
                    support.getTransferable().getTransferData(DataFlavor.imageFlavor);

                BufferedImage b = new BufferedImage(
                    img.getWidth(null),
                    img.getHeight(null),
                    BufferedImage.TYPE_INT_ARGB
                );

                b.getGraphics().drawImage(img, 0, 0, null);
                ImageIO.write(b, "png", dest.toFile());
            }

            folder.imageFile = dest.toString();
            FolderStorage.save(FolderStorage.load());
            onSuccess.run();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
