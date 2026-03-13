package engine;

import controller.GameController;
import controller.KeyboardController;
import model.GameWorld;
import view.GamePanel;
import view.ShopPanel;

import javax.swing.*;
import java.awt.*;


public final class GameEngine {

    public static void start() {
        new GameEngine().run();
    }

    private GameEngine() {}

    private void run() {
        GameWorld world = new GameWorld();
        GamePanel panel = new GamePanel(world);
        panel.setFocusable(false);                     

        JFrame frame = new JFrame("Dungeon Crawler");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);

        
        KeyboardController keys = new KeyboardController(world.player(), world);
        keys.setOpenShop(() -> ShopPanel.open(frame, world.player()));
        frame.addKeyListener(keys);

        
        final Timer[] loop = new Timer[1];
        loop[0] = new Timer(100, e -> {
            world.update(100);
            panel.repaint();
            if (world.player().health() <= 0) {
                loop[0].stop();
                JOptionPane.showMessageDialog(frame,
                        "You have died!\nGame Over.",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE);
                exitToMenu(frame, world);
            }
        });

        
        keys.setPause(() -> {
            loop[0].stop();
            GameController.pauseDialog(
                    frame,
                    () -> { loop[0].start(); frame.requestFocusInWindow(); },
                    () -> exitToMenu(frame, world)
            );
        });

        loop[0].start();
        frame.setVisible(true);
        frame.requestFocusInWindow();                  
    }

    
    private void exitToMenu(JFrame frame, GameWorld w) {
        try { SaveManager.save(w); } catch (Exception ignored) {}
        frame.dispose();
        SwingUtilities.invokeLater(GameLauncher::showMenu);
    }
}