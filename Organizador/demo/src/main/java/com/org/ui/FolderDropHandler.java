package com.org.ui;

import com.org.model.Folder;
import com.org.model.ImageItem;
import com.org.storage.FolderStorage;

import javax.swing.*;
import java.awt.datatransfer.Transferable;

public class FolderDropHandler extends TransferHandler {

    private final Folder target;
    private final Folder root;
    private final Runnable refresh;

    public FolderDropHandler(Folder target, Folder root, Runnable refresh) {
        this.target = target;
        this.root = root;
        this.refresh = refresh;
    }

    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDataFlavorSupported(ExplorerTransferable.FLAVOR);
    }

    @Override
    public boolean importData(TransferSupport support) {
        try {
            Transferable t = support.getTransferable();
            Object obj = t.getTransferData(ExplorerTransferable.FLAVOR);

            if (obj instanceof Folder draggedFolder) {
                moveFolder(draggedFolder);
            }

            if (obj instanceof ImageItem image) {
                moveImage(image);
            }

            FolderStorage.save(root);
            refresh.run();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void moveFolder(Folder dragged) {
        if (dragged == target) return;
        removeFolder(root, dragged);
        target.children.add(dragged);
    }

    private void moveImage(ImageItem img) {
        removeImage(root, img);
        target.images.add(img);
    }

    private boolean removeFolder(Folder parent, Folder targetFolder) {
        if (parent.children.remove(targetFolder))
            return true;

        for (Folder f : parent.children)
            if (removeFolder(f, targetFolder))
                return true;

        return false;
    }

    private boolean removeImage(Folder folder, ImageItem img) {
        if (folder.images.remove(img))
            return true;

        for (Folder f : folder.children)
            if (removeImage(f, img))
                return true;

        return false;
    }
}
