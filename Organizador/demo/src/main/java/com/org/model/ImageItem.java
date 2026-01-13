package com.org.model;

import java.util.UUID;

public class ImageItem {

    public String id = UUID.randomUUID().toString();
    public String name;
    public String imageFile;
    public String notes = "";

    public ImageItem(String name, String imageFile) {
        this.name = name;
        this.imageFile = imageFile;
    }
}
