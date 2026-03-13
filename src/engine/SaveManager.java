package engine;

import model.GameWorld;

import java.io.*;


public final class SaveManager {
    private static final String FILE = "savegame.dat";

    private SaveManager() {  }

    public static void save(GameWorld w) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(FILE))) {
            out.writeObject(w);
        }
    }

    public static GameWorld load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(FILE))) {
            return (GameWorld) in.readObject();
        }
    }
}