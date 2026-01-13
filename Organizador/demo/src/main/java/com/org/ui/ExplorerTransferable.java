package com.org.ui;

import com.org.model.Folder;
import com.org.model.ImageItem;

import java.awt.datatransfer.*;

public class ExplorerTransferable implements Transferable {

    public static final DataFlavor FLAVOR =
        new DataFlavor(Object.class, "ExplorerItem");

    private final Object data;

    public ExplorerTransferable(Folder folder) {
        this.data = folder;
    }

    public ExplorerTransferable(ImageItem image) {
        this.data = image;
    }

    @Override
    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[]{FLAVOR};
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor flavor) {
        return FLAVOR.equals(flavor);
    }

    @Override
    public Object getTransferData(DataFlavor flavor) {
        return data;
    }
}
