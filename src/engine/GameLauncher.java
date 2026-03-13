package engine;

import controller.GameController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;


public final class GameLauncher {

    private GameLauncher() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameLauncher::showMenu);
    }

    public static void showMenu() {
        JFrame menu = new JFrame("Dungeon Crawler");
        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menu.setSize(400, 300);
        menu.setResizable(false);
        menu.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.DARK_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);

        Font big = new Font("SansSerif", Font.BOLD, 24);

        JButton start = button("Start Game", big);
        JButton load  = button("Load Game" , big);
        JButton exit  = button("Exit Game" , big);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(start, gbc);
        gbc.gridy = 1;               panel.add(load , gbc);
        gbc.gridy = 2;               panel.add(exit , gbc);

        start.addActionListener((ActionEvent e) -> {
            menu.dispose();
            GameController.startNew();
        });

        load.addActionListener(e -> tryLoadSave(menu));

        exit.addActionListener(e -> System.exit(0));

        menu.add(panel);
        menu.setVisible(true);
    }

    
    private static JButton button(String text, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);
        b.setPreferredSize(new Dimension(200, 50));
        return b;
    }

    private static void tryLoadSave(JFrame owner) {
        File f = new File("savegame.dat");
        if (!f.exists()) {
            JOptionPane.showMessageDialog(owner, "No saved game found.",
                    "Load Game", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            var world = SaveManager.load();
            owner.dispose();
            GameController.loadSaved(world);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(owner,
                    "Could not load the saved game.",
                    "Load Game", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}