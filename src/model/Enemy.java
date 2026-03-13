package model;

import engine.ResourceLoader;
import java.awt.image.BufferedImage;
import java.io.Serializable;


public class Enemy implements Serializable {
    private static final long serialVersionUID = 1L;

    
    private String spritePath;
    private transient BufferedImage sprite;

    
    private Position pos;

    
    private int health;
    private final int maxHealth;
    private int damage;
    private int moveCooldownMs;
    private int attackCooldownMs;
    private long lastMoveTime   = 0;
    private long lastAttackTime = 0;

    
    private int goldReward = 0;

    public Enemy(Position start) {
        this.pos            = start;
        this.maxHealth      = 30;    
        this.health         = maxHealth;
        this.damage         = 5;
        this.moveCooldownMs   = 800;
        this.attackCooldownMs = 1000;
    }

    
    public void setSpriteAndStats(String path, int dmg, int atkCooldown, int moveCooldown) {
        this.spritePath       = path;
        this.sprite           = ResourceLoader.get(path);
        this.damage           = dmg;
        this.attackCooldownMs = atkCooldown;
        this.moveCooldownMs   = moveCooldown;
    }

    
    public void setHealth(int hp) {
        this.health = hp;
    }

    
    public void setReward(int gold) {
        this.goldReward = gold;
    }

    
    public int getReward() {
        return goldReward;
    }

    
    public BufferedImage sprite() {
        if (sprite == null && spritePath != null) {
            sprite = ResourceLoader.get(spritePath);
        }
        return sprite;
    }

    
    public String spritePath() {
        return spritePath;
    }

    
    public void aiMoveTowards(Position target, GameWorld world) {
        long now = System.currentTimeMillis();
        if (now - lastMoveTime < moveCooldownMs) return;

        int dx = Integer.compare(target.x(), pos.x());
        int dy = Integer.compare(target.y(), pos.y());

        
        if (dx != 0) {
            Position nxt = new Position(pos.x() + dx, pos.y());
            if (!nxt.equals(world.player().position())
                    && world.isWalkable(nxt.x(), nxt.y())) {
                pos = nxt;
                lastMoveTime = now;
                return;
            }
        }
        
        if (dy != 0) {
            Position nxt = new Position(pos.x(), pos.y() + dy);
            if (!nxt.equals(world.player().position())
                    && world.isWalkable(nxt.x(), nxt.y())) {
                pos = nxt;
                lastMoveTime = now;
            }
        }
    }

    
    public void tryAttackPlayer(GameWorld world) {
        Position p = world.player().position();
        int dist = Math.abs(p.x()-pos.x()) + Math.abs(p.y()-pos.y());
        long now = System.currentTimeMillis();
        if (dist == 1 && now - lastAttackTime >= attackCooldownMs) {
            world.player().damage(damage);
            lastAttackTime = now;
        }
    }

    
    public void damage(int amt) {
        health = Math.max(0, health - amt);
    }

    
    public int health()    { return health;    }
    public int maxHealth() { return maxHealth; }
    public Position position() { return pos;   }

    
    public void tick(long dt) {}
}
