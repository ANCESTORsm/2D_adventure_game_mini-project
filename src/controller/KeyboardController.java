package controller;

import model.GameWorld;
import model.Player;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;


public final class KeyboardController extends KeyAdapter {

    private final Player    player;
    private final GameWorld world;

    
    private Runnable onOpenShop;
    private Runnable onPause;
    private Runnable onFinish;

    public KeyboardController(Player player, GameWorld world) {
        this.player = player;
        this.world  = world;
    }

    
    
    
    public void setOpenShop(Runnable r) { onOpenShop = r; }
    public void setPause   (Runnable r) { onPause    = r; }
    public void setFinish  (Runnable r) { onFinish   = r; }

    
    
    
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {

            
            case KeyEvent.VK_W -> player.move( 0, -1, world);
            case KeyEvent.VK_S -> player.move( 0,  1, world);
            case KeyEvent.VK_A -> player.move(-1,  0, world);
            case KeyEvent.VK_D -> player.move( 1,  0, world);

            
            case KeyEvent.VK_E -> handleInteract();

            
            case KeyEvent.VK_P -> {
                if (onPause != null) onPause.run();
            }

            
            case KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3,
                 KeyEvent.VK_4, KeyEvent.VK_5, KeyEvent.VK_6,
                 KeyEvent.VK_7, KeyEvent.VK_8, KeyEvent.VK_9 ->
                    player.equipSlot(e.getKeyCode() - KeyEvent.VK_1);

            default -> {  }
        }
    }

    
    private void handleInteract() {
        if (world.playerAtShop()) {
            if (onOpenShop != null) onOpenShop.run();
            return;
        }
        if (world.playerAtFinish()) {
            if (onFinish != null) onFinish.run();
        }
    }
}