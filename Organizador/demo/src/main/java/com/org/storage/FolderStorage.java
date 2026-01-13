package com.org.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.org.model.Folder;

import java.io.*;
import java.nio.file.*;

public class FolderStorage {

    private static final Path BASE = Path.of("C:/OrganizadorApp");
    private static final Path JSON = BASE.resolve("data.json");
    public static final Path IMAGES = BASE.resolve("images");

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    static {
        try {
            Files.createDirectories(IMAGES);
        } catch (IOException ignored) {}
    }

    public static Folder load() {
        if (!Files.exists(JSON))
            return new Folder("Raiz", "");

        try (Reader r = Files.newBufferedReader(JSON)) {
            return gson.fromJson(r, Folder.class);
        } catch (Exception e) {
            return new Folder("Raiz", "");
        }
    }

    public static void save(Folder root) {
        try (Writer w = Files.newBufferedWriter(JSON)) {
            gson.toJson(root, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
