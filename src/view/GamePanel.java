package view;

 import controller.KeyboardController;
 import controller.GameController;     
 import engine.GameLauncher;
 import engine.ResourceLoader;
 import model.*;

import model.item.Item;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;


public final class GamePanel extends JPanel {

    
    private static final int    DEFAULT_TILE = 48;
    private static final String HEART        = "/textures/heart.png";
    private static final String COIN         = "/textures/coin.png";
    private static final String ARMOR        = "/textures/armor.png";
    private static final String FONT_TTF     = "/fonts/PixelPurl.ttf";

    
    private final GameWorld world;
    private final Player    player;

    
    private final BufferedImage heartImg;
    private final BufferedImage coinImg;
    private final BufferedImage armorImg;
    private final Font          baseFont;

    public GamePanel(GameWorld world) {
        this.world  = world;
        this.player = world.player();

        
        heartImg = ResourceLoader.get(HEART);
        coinImg  = ResourceLoader.get(COIN);
        armorImg = ResourceLoader.get(ARMOR);
        baseFont = loadFont();

        
        setPreferredSize(new Dimension(
                GameWorld.WIDTH * DEFAULT_TILE,
                GameWorld.HEIGHT * DEFAULT_TILE
        ));
        setFocusable(true);

        
        KeyboardController kc = new KeyboardController(player, world);
        kc.setOpenShop(() -> ShopPanel.open(
                (JFrame) SwingUtilities.getWindowAncestor(this), player
        ));
        kc.setPause(() -> GameController.pauseDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                () -> requestFocusInWindow(),
                () -> SwingUtilities.invokeLater(() -> {
                    SwingUtilities.getWindowAncestor(this).dispose();
                    GameLauncher.showMenu();
                })
        ));
        kc.setFinish(this::handleWin);
        addKeyListener(kc);

        
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent me) {
                int tile = Math.min(getWidth()  / GameWorld.WIDTH,
                        getHeight() / GameWorld.HEIGHT);
                int tx = me.getX() / tile;
                int ty = me.getY() / tile;

                Position pPos = player.position();
                
                if (Math.abs(tx - pPos.x()) + Math.abs(ty - pPos.y()) <= 1) {
                    List<Enemy> list = world.enemies();
                    for (int i = 0; i < list.size(); i++) {
                        Enemy e = list.get(i);
                        if (e.position().x() == tx && e.position().y() == ty) {
                            e.damage(player.attackDamage());
                            if (e.health() <= 0) {
                                player.addGold(e.getReward());
                                list.remove(i);
                            }
                            repaint();
                            break;
                        }
                    }
                }
            }
        });

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    
    
    

    private Font loadFont() {
        try (InputStream in = getClass().getResourceAsStream(FONT_TTF)) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {}
        return new Font("SansSerif", Font.PLAIN, 12);
    }

    
    private void handleWin() {
        JOptionPane.showMessageDialog(
                this,
                "<html><center><h1>You Win!</h1><br>Congratulations, you completed the game.</center></html>",
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE
        );
        
        SwingUtilities.getWindowAncestor(this).dispose();
        SwingUtilities.invokeLater(() -> GameLauncher.main(new String[0]));
    }

    
    
    

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        int tile = Math.min(getWidth() / GameWorld.WIDTH,
                getHeight() / GameWorld.HEIGHT);
        if (tile <= 0) return;

        Graphics2D g = (Graphics2D) g0;

        
        for (int x = 0; x < GameWorld.WIDTH ; x++)
            for (int y = 0; y < GameWorld.HEIGHT; y++)
                g.drawImage(
                        world.tile(x, y).image(),
                        x * tile, y * tile, tile, tile, null
                );

        
        for (Obstacle o : world.obstacles()) {
            BufferedImage img = o.sprite();
            int w = o.widthTiles()  * tile;
            int h = o.heightTiles() * tile;
            
            if (o.spritePath().endsWith("tree.png")) {
                w = (int) (tile * 1.9);
            }
            g.drawImage(img, o.position().x() * tile,
                    o.position().y() * tile,
                    w, h, null);
        }

        
        g.setFont(baseFont.deriveFont(Font.BOLD, tile * 0.30f));
        for (Enemy e : world.enemies()) {
            BufferedImage img = e.sprite();
            if (img == null) continue;

            int ex = e.position().x() * tile;
            int ey = e.position().y() * tile;
            int size = (int) (tile * 1.5);
            int dx = ex - (size - tile) / 2;
            int dy = ey - (size - tile) / 2;
            g.drawImage(img, dx, dy, size, size, null);

            String hp = String.valueOf(e.health());
            FontMetrics fm = g.getFontMetrics();
            int strX = ex + (tile - fm.stringWidth(hp)) / 2;
            int strY = ey - 4;
            g.setColor(Color.WHITE);
            g.drawString(hp, strX, strY);
        }

        
        Position pp = player.position();
        g.drawImage(player.sprite(),
                pp.x() * tile, pp.y() * tile,
                tile, tile, null);

        
        drawHUD(g, tile);
    }

    
    
    

    private void drawHUD(Graphics2D g, int tile) {
        int margin = tile / 8;
        int lineH  = (int) (tile * 0.55);
        int icon   = (int) (tile * 0.60);

        
        Font titleFont = baseFont.deriveFont(Font.BOLD, tile * 0.40f);
        g.setFont(titleFont);
        String title = "Inventory";
        int titleW   = g.getFontMetrics().stringWidth(title);

        
        Font itemFont = baseFont.deriveFont(Font.PLAIN, tile * 0.30f);
        g.setFont(itemFont);
        FontMetrics fmItem = g.getFontMetrics();

        int invCnt   = player.inventory().size();
        int statsRow = 3;

        
        int widest = 0;
        for (int i = 0; i < invCnt; i++) {
            widest = Math.max(widest, fmItem.stringWidth((i + 1) + "."));
        }
        int panelW = margin
                + Math.max(titleW, icon + margin / 3 + widest)
                + icon
                + margin * 2;

        
        int hudH = margin
                + g.getFontMetrics().getAscent()
                + margin
                + invCnt * lineH
                + margin / 2
                + statsRow * (icon + margin / 2)
                + margin;

        
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, panelW, hudH);

        
        int y = margin + g.getFontMetrics().getAscent();
        g.setColor(Color.WHITE);
        g.setFont(titleFont);
        g.drawString(title, margin, y);

        
        y += margin;
        g.setFont(itemFont);
        int idx = 1;
        for (Item it : player.inventory()) {
            BufferedImage ic = ResourceLoader.get(it.iconPath());
            g.drawImage(ic, margin, y - icon / 4, icon, icon, null);
            g.drawString(idx + ".", margin + icon + margin / 3,
                    y + icon / 2);
            y += lineH;
            idx++;
            if (y > hudH - icon * statsRow) break; 
        }

        
        y += margin / 2;
        g.drawImage(heartImg, margin, y, icon, icon, null);
        g.drawString(String.valueOf(player.health()),
                margin + icon + margin / 3,
                y + icon - g.getFontMetrics().getDescent());

        y += icon + margin / 2;
        g.drawImage(armorImg, margin, y, icon, icon, null);
        g.drawString(String.valueOf(player.armorValue()),
                margin + icon + margin / 3,
                y + icon - g.getFontMetrics().getDescent());

        y += icon + margin / 2;
        g.drawImage(coinImg, margin, y, icon, icon, null);
        g.drawString(String.valueOf(player.gold()),
                margin + icon + margin / 3,
                y + icon - g.getFontMetrics().getDescent());
    }
}