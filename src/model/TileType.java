
package model;

import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;


public enum TileType {

    GRASS     ("/textures/grass.png",  true),
    STONE     ("/textures/stone.png",  false),   
    FLOOR     ("/textures/floor.png",  true),    
    CAVE_WALL ("/textures/tile.png",   false);   

    private final String  texturePath;
    private final boolean walkable;
    private transient Image image;

    TileType(String texturePath, boolean walkable) {
        this.texturePath = texturePath;
        this.walkable    = walkable;
        loadImage();
    }

    private void loadImage() {
        try {
            image = ImageIO.read(getClass().getResource(texturePath));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load texture: " + texturePath, e);
        }
    }

    
    public Image image() {
        return image;
    }

    
    public boolean isWalkable() {
        return walkable;
    }

    
    public String texturePath() {
        return texturePath;
    }
}
