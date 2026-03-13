package view;

import model.GameWorld;
import javax.swing.*;

public final class GameFrame extends JFrame {

    private final GamePanel panel;

    public GameFrame(GameWorld world) {
        super("Dungeon Crawler");
        panel = new GamePanel(world);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);                 
        add(panel);
        pack();                             
        setLocationRelativeTo(null);        
        setVisible(true);
    }

    public GamePanel getGamePanel() { return panel; }
}
