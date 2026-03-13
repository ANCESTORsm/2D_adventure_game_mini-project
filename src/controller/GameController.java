package controller;

import engine.SaveManager;
import model.GameWorld;
import view.GamePanel;
import view.GameWindow;
import view.ShopPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;


public final class GameController {

    private static final int TICK_MS = 100;   

    
    private final GameWorld  world;
    private final GamePanel  panel;
    private final GameWindow window;
    private final Timer      loop;

    
    public static void startNew()             { new GameController(new GameWorld()).start(); }
    public static void loadSaved(GameWorld w) { new GameController(w).start(); }

    private GameController(GameWorld w) {
        
        world  = w;
        panel  = new GamePanel(world);
        panel.setFocusable(false);                   
        window = new GameWindow(panel);

        
        loop = new Timer(TICK_MS, e -> runFrame());  

        
        var keys = new KeyboardController(world.player(), world);
        keys.setOpenShop(() -> ShopPanel.open(window, world.player()));
        keys.setPause(this::showPauseMenu);
        keys.setFinish(() -> {                       
            loop.stop();
            window.showVictory(this::exitToMenu);
        });
        window.addKeyListener(keys);

        
        window.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        window.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exitToMenu(); }
        });
    }

    private void start() {
        loop.start();
        window.setVisible(true);
        window.requestFocusInWindow();
    }

    
    private void runFrame() {
        world.update(TICK_MS);
        panel.repaint();

        if (world.player().health() <= 0) {
            loop.stop();
            window.showGameOver(this::exitToMenu);
        }
    }

    
    private void showPauseMenu() {
        loop.stop();
        pauseDialog(window,
                () -> { loop.start(); window.requestFocusInWindow(); },
                this::exitToMenu);
    }

    public static void pauseDialog(JFrame owner,
                                   Runnable onResume,
                                   Runnable onExit) {
        JDialog dlg = new JDialog(owner, "Game Paused", true);
        dlg.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        dlg.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);

        JButton resume = new JButton("Continue");
        JButton exit   = new JButton("Exit to Menu");

        gbc.gridx = 0; gbc.gridy = 0; dlg.add(resume, gbc);
        gbc.gridy = 1;               dlg.add(exit  , gbc);

        resume.addActionListener(e -> { dlg.dispose(); onResume.run(); });
        exit  .addActionListener(e -> { dlg.dispose(); onExit  .run(); });

        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    
    private void exitToMenu() {
        loop.stop();
        saveAsync();
        window.dispose();
        SwingUtilities.invokeLater(engine.GameLauncher::showMenu);
    }

    private void saveAsync() {
        new Thread(() -> {
            try { SaveManager.save(world); }
            catch (IOException ex) { ex.printStackTrace(); }
        }, "save-thread").start();
    }
}