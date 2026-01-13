package com.org.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Folder {

    public String id = UUID.randomUUID().toString();
    public String name;
    public String description;
    public String imageFile;

    public List<Folder> children = new ArrayList<>();
    public List<ImageItem> images = new ArrayList<>();

    public Folder(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
