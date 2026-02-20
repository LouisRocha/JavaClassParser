package org.example;

import javax.swing.SwingUtilities;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Blackboard {

    // ---- slots (indices) ----
    public static final int FILES           = 0; // List<FileInfo>
    public static final int SOURCE_BY_PATH  = 1; // Map<String path, String source>
    public static final int CLASSES_BY_NAME = 2; // Map<String simpleName, ClassDescriptor>
    public static final int RELATIONS       = 3; // List<Relation>
    public static final int SELECTED_FILE   = 4; // String (repo-relative path) or null

    private static Blackboard instance;
    private final Vector<Object> data;
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    private Blackboard() {
        data = new Vector<>(5);
        data.setSize(5); // allow set(i, ...)
        // sensible defaults to avoid NPEs
        data.set(FILES,           new ArrayList<FileInfo>());
        data.set(SOURCE_BY_PATH,  new LinkedHashMap<String, String>());
        data.set(CLASSES_BY_NAME, new LinkedHashMap<String, ClassDescriptor>());
        data.set(RELATIONS,       new ArrayList<Relation>());
        data.set(SELECTED_FILE,   null);
    }

    public static synchronized Blackboard getInstance() {
        if (instance == null) instance = new Blackboard();
        return instance;
    }

    public static Blackboard get() {
        return instance;
    }

    @SuppressWarnings("unchecked")
    public synchronized <T> T read(int slot) {
        return (T) data.get(slot);
    }

    public synchronized void write(int slot, Object value) {
        data.set(slot, value);
        fire(slot);
    }

    // convenience for the left panel
    public void setSelectedFile(String path) { write(SELECTED_FILE, path); }

    // ---- optional observer support (panels/KS can repaint/run) ----
    public interface Listener { void onWrite(int slot, Blackboard bb); }
    public void addListener(Listener l) { listeners.add(l); }
    public void removeListener(Listener l) { listeners.remove(l); }

    private void fire(int slot) {
        SwingUtilities.invokeLater(() -> {
            for (Listener l : listeners) l.onWrite(slot, this);
        });
    }
}
