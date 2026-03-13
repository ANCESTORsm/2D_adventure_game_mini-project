package model;

import engine.ResourceLoader;
import java.awt.image.BufferedImage;
import java.io.Serializable;


public final class Obstacle implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Position pos;          
    private final int widthTiles;
    private final int heightTiles;
    private final String spritePath;
    private transient BufferedImage sprite;

    public Obstacle(Position pos, int w, int h, String path) {
        this.pos = pos;
        this.widthTiles = w;
        this.heightTiles = h;
        this.spritePath = path;
        this.sprite = ResourceLoader.get(path);
    }

    
    public Position position()      { return pos; }
    public int widthTiles()         { return widthTiles; }
    public int heightTiles()        { return heightTiles; }
    public BufferedImage sprite()   { return sprite; }
    public String spritePath()      { return spritePath; }

    
    public boolean covers(int x,int y) {
        if (spritePath.endsWith("tree.png")) {
            
            return x == pos.x() && y == pos.y() + (heightTiles - 1);
        }
        
        return x >= pos.x() && x < pos.x() + widthTiles &&
                y >= pos.y() && y < pos.y() + heightTiles;
    }

    
    private Object readResolve() {
        sprite = ResourceLoader.get(spritePath);
        return this;
    }
}
