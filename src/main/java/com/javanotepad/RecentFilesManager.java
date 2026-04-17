package com.javanotepad;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class RecentFilesManager {

    private static final int MAX_RECENT = 10;
    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".javanotepad";
    private static final String RECENT_FILE = CONFIG_DIR + File.separator + "recent.txt";

    private final List<String> recentFiles = new ArrayList<>();

    public RecentFilesManager() {
        load();
    }

    public void addFile(File file) {
        if (file == null || !file.exists()) return;
        String path = file.getAbsolutePath();
        recentFiles.remove(path);
        recentFiles.add(0, path);
        while (recentFiles.size() > MAX_RECENT) {
            recentFiles.remove(recentFiles.size() - 1);
        }
        save();
    }

    public List<String> getRecentFiles() {
        return new ArrayList<>(recentFiles);
    }

    public void clear() {
        recentFiles.clear();
        save();
    }

    private void load() {
        recentFiles.clear();
        File f = new File(RECENT_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null && recentFiles.size() < MAX_RECENT) {
                line = line.trim();
                if (!line.isEmpty() && new File(line).exists()) {
                    recentFiles.add(line);
                }
            }
        } catch (IOException e) {
            // Ignore load errors
        }
    }

    private void save() {
        try {
            File dir = new File(CONFIG_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            try (PrintWriter pw = new PrintWriter(new FileWriter(RECENT_FILE))) {
                for (String path : recentFiles) {
                    pw.println(path);
                }
            }
        } catch (IOException e) {
            // Ignore save errors
        }
    }
}
