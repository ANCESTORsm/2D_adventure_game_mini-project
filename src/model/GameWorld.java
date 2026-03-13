
package model;

import java.io.Serializable;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import model.item.CastleKey;


public final class GameWorld implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int WIDTH  = MapData.W;   
    public static final int HEIGHT = MapData.H;   

    
    private static final String TREE        = "/textures/tree.png";
    private static final String HOUSE       = "/textures/house.png";
    private static final String SHOPKEEPER  = "/textures/shopkeeper.png";
    private static final String BED         = "/textures/bed.png";
    private static final String CANDLE      = "/textures/candle.png";
    private static final String BATH        = "/textures/bath.png";
    private static final String CARPET      = "/textures/carpet.png";

    private static final String MOB1_A      = "/textures/forest_mob_1.png";
    private static final String MOB1_B      = "/textures/forest_mob_1.2.png";
    private static final String MOB2        = "/textures/forest_mob_2.png";

    private static final String DRAGON      = "/textures/dragon.png";

    private final Map<Level, MapData> levels = new EnumMap<>(Level.class);
    private Level current               = Level.MAIN;
    private final Player player         = new Player(new Position(WIDTH/2, HEIGHT/2));

    public GameWorld() {
        levels.put(Level.MAIN,   makeMain());
        levels.put(Level.FOREST, makeForest());
        levels.put(Level.CAVE,   makeCave());
        levels.put(Level.CASTLE, makeCastle());
    }

    
    public Player player() { return player; }

    
    public java.util.List<Obstacle> obstacles() {
        return levels.get(current).obstacles;
    }

    
    public java.util.List<Enemy> enemies() {
        return levels.get(current).enemies;
    }

    
    public TileType tile(int x, int y) {
        return levels.get(current).tile(x,y);
    }

    
    public boolean playerAtShop() {
        if (current != Level.MAIN) return false;
        Position p = player.position();
        for (Obstacle o : levels.get(Level.MAIN).obstacles) {
            if (o.spritePath().endsWith("shopkeeper.png")) {
                int ox = o.position().x(), oy = o.position().y();
                int ow = o.widthTiles(), oh = o.heightTiles();
                if (p.x() >= ox-1 && p.x() <= ox+ow &&
                        p.y() >= oy-1 && p.y() <= oy+oh)
                    return true;
            }
        }
        return false;
    }

    
    public boolean playerAtFinish() {
        if (current != Level.CASTLE) return false;
        Position p = player.position();
        for (Obstacle o : levels.get(Level.CASTLE).obstacles) {
            if (o.spritePath().endsWith("bath.png")) {
                int ox = o.position().x(), oy = o.position().y();
                int ow = o.widthTiles(), oh = o.heightTiles();
                if (p.x() >= ox-1 && p.x() <= ox+ow &&
                        p.y() >= oy-1 && p.y() <= oy+oh)
                    return true;
            }
        }
        return false;
    }

    
    public boolean isWalkable(int x, int y) {
        if (current == Level.MAIN && x == WIDTH-1 && y == HEIGHT/2) {
            boolean hasKey = player.inventory().stream()
                    .anyMatch(it -> it instanceof CastleKey);
            if (!hasKey) return false;
        }
        if (!tile(x,y).isWalkable()) return false;
        for (Obstacle o : obstacles()) {
            if (!o.spritePath().endsWith("carpet.png") && o.covers(x,y))
                return false;
        }
        for (Enemy e : enemies()) {
            if (e.position().x() == x && e.position().y() == y)
                return false;
        }
        return true;
    }

    
    public void update(long dt) {
        player.tick(dt);
        for (Enemy e : enemies()) {
            e.tick(dt);
            e.aiMoveTowards(player.position(), this);
            e.tryAttackPlayer(this);
        }
    }

    
    void checkTransition() {
        int x = player.position().x(), y = player.position().y(), mid = HEIGHT/2;
        switch (current) {
            case MAIN:
                if (x == WIDTH/2 && y == 0)
                    switchTo(Level.FOREST, new Position(WIDTH/2, HEIGHT-2));
                else if (x == WIDTH/2 && y == HEIGHT-1)
                    switchTo(Level.CAVE, new Position(WIDTH/2, 1));
                else if (x == WIDTH-1 && y == mid) {
                    boolean hasKey = player.inventory().stream()
                            .anyMatch(it -> it instanceof CastleKey);
                    if (hasKey) switchTo(Level.CASTLE, new Position(1, mid));
                }
                break;
            case FOREST:
                if (x == WIDTH/2 && y == HEIGHT-1)
                    switchTo(Level.MAIN, new Position(WIDTH/2, 1));
                break;
            case CAVE:
                if (x == WIDTH/2 && y == 0)
                    switchTo(Level.MAIN, new Position(WIDTH/2, HEIGHT-2));
                break;
            case CASTLE:
                if (x == 0 && y == mid)
                    switchTo(Level.MAIN, new Position(WIDTH-2, mid));
                break;
        }
    }

    private void switchTo(Level next, Position spawn) {
        current = next;
        player.setPosition(spawn);
    }

    

    private MapData makeMain() {
        TileType[][] m = borderStone(all(TileType.GRASS));
        int mid = HEIGHT/2;
        m[WIDTH/2][0]        = TileType.GRASS;
        m[WIDTH/2][HEIGHT-1] = TileType.GRASS;
        m[WIDTH-1][mid]      = TileType.GRASS;

        MapData d = new MapData(m);
        d.obstacles.add(new Obstacle(new Position(4,5),  3,4, HOUSE));
        d.obstacles.add(new Obstacle(new Position(13,5), 3,4, HOUSE));
        d.obstacles.add(new Obstacle(new Position(5,10), 2,3, SHOPKEEPER));

        Position[] trees = {
                new Position(2,4), new Position(8,4), new Position(11,4),
                new Position(6,8), new Position(10,9), new Position(16,8)
        };
        for (Position p : trees)
            d.obstacles.add(new Obstacle(p,2,2,TREE));
        return d;
    }

    private MapData makeForest() {
        TileType[][] m = borderStone(all(TileType.GRASS));
        m[WIDTH/2][HEIGHT-1] = TileType.GRASS;
        MapData d = new MapData(m);

        Position[] trees = {
                new Position(3,3), new Position(6,4), new Position(9,2),
                new Position(12,5), new Position(15,3), new Position(5,8),
                new Position(10,7), new Position(14,9), new Position(7,11),
                new Position(12,12),new Position(2,6), new Position(4,10),
                new Position(8,6), new Position(11,9),new Position(13,6),
                new Position(17,4),new Position(3,12),new Position(9,5)
        };
        for (Position p : trees)
            d.obstacles.add(new Obstacle(p,2,2,TREE));

        Enemy e1 = new Enemy(new Position(5,5));
        e1.setHealth(60);
        e1.setSpriteAndStats(MOB1_A, 8, 1000, 800);
        e1.setReward(70);

        Enemy e2 = new Enemy(new Position(14,4));
        e2.setHealth(60);
        e2.setSpriteAndStats(MOB1_B, 8, 1000, 800);
        e2.setReward(70);

        Enemy e3 = new Enemy(new Position(10,10));
        e3.setHealth(70);
        e3.setSpriteAndStats(MOB2, 12, 1000, 800);
        e3.setReward(70);

        d.enemies.add(e1);
        d.enemies.add(e2);
        d.enemies.add(e3);
        return d;
    }

    private MapData makeCave() {
        TileType[][] m = borderStone(all(TileType.FLOOR));
        Random r = new Random();
        for (int x = 1; x < WIDTH-1; x++)
            for (int y = 1; y < HEIGHT-1; y++)
                if (r.nextDouble() < 0.12) m[x][y] = TileType.CAVE_WALL;
        m[WIDTH/2][0] = TileType.FLOOR;
        MapData d = new MapData(m);

        Enemy dragon = new Enemy(new Position(WIDTH/2, HEIGHT/2 + 1));
        dragon.setHealth(120);
        dragon.setSpriteAndStats(DRAGON, 20, 1500, 500);
        dragon.setReward(500);
        d.enemies.add(dragon);
        return d;
    }

    private MapData makeCastle() {
        TileType[][] m = borderStone(all(TileType.FLOOR));
        int mid = HEIGHT/2;
        m[0][mid] = TileType.FLOOR;
        MapData d = new MapData(m);
        d.obstacles.add(new Obstacle(new Position(1,1),    3,3, BED));
        d.obstacles.add(new Obstacle(new Position(1,mid-1),1,1, CANDLE));
        d.obstacles.add(new Obstacle(new Position(1,mid+1),1,1, CANDLE));
        d.obstacles.add(new Obstacle(new Position(3,3),   14,9, CARPET));
        d.obstacles.add(new Obstacle(new Position(WIDTH/2-1,HEIGHT/2-1),3,3, BATH));
        return d;
    }

    

    private static TileType[][] all(TileType base) {
        TileType[][] arr = new TileType[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x++)
            for (int y = 0; y < HEIGHT; y++)
                arr[x][y] = base;
        return arr;
    }

    private static TileType[][] borderStone(TileType[][] arr) {
        for (int x = 0; x < WIDTH; x++) {
            arr[x][0]        = TileType.STONE;
            arr[x][HEIGHT-1] = TileType.STONE;
        }
        for (int y = 0; y < HEIGHT; y++) {
            arr[0][y]        = TileType.STONE;
            arr[WIDTH-1][y]  = TileType.STONE;
        }
        return arr;
    }
}
