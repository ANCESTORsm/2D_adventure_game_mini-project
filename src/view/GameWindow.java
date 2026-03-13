package view;

import javax.swing.*;
import java.awt.*;


public final class GameWindow extends JFrame {

    public GameWindow(GamePanel panel) {
        super("Dungeon Crawler");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(panel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    
    public void showGameOver(Runnable onClose) {
        JOptionPane.showMessageDialog(
                this,
                "You have died!\nGame Over.",
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE
        );
        onClose.run();
    }

    
    public void showVictory(Runnable onClose) {
        JOptionPane.showMessageDialog(
                this,
                "Congratulations!\nYou Win!",
                "Victory",
                JOptionPane.INFORMATION_MESSAGE
        );
        onClose.run();
    }
}