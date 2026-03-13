
package model;

import engine.ResourceLoader;
import model.item.*;

import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public final class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String SPRITE = "/textures/geralt.png";

    
    private transient BufferedImage sprite = ResourceLoader.get(SPRITE);

    
    private Position pos;

    
    private int health = 100;
    private int gold   = 80;

    
    private final List<Item> inventory = new ArrayList<>();
    private Weapon equippedWeapon = null;
    private Armor  equippedArmor  = null;

    public Player(Position start) {
        this.pos = start;
    }

    
    public void move(int dx, int dy, GameWorld w) {
        Position next = pos.translate(dx, dy);
        if (w.isWalkable(next.x(), next.y())) {
            pos = next;
            w.checkTransition();
        }
    }

    
    public void tick(long dt) {  }

    
    
    public float damageReduction() {
        return equippedArmor == null ? 0f
                : equippedArmor.reduction();
    }

    
    public void damage(int amt) {
        int taken = Math.round(amt * (1f - damageReduction()));
        health = Math.max(0, health - taken);
    }

    
    public void heal(int amt) {
        health = Math.min(100, health + amt);
    }

    
    public int attackDamage() {
        return equippedWeapon == null ? 5
                : equippedWeapon.damage();
    }

    
    public int attackCooldown() {
        return equippedWeapon == null ? 900
                : equippedWeapon.cooldownMs();
    }

    public void addGold(int amt) { gold = Math.max(0, gold + amt); }

    
    public void addItem(Item it) { inventory.add(it); }

    
    public void equipSlot(int index) {
        if (index < 0 || index >= inventory.size()) return;
        Item it = inventory.get(index);

        if (it instanceof Weapon w) {
            equippedWeapon = w;
        }
        else if (it instanceof Armor a) {
            equippedArmor = a;
            inventory.remove(index);
        }
        else if (it instanceof Potion) {
            heal(50);
            inventory.remove(index);
        }
        
    }

    
    public Position       position()   { return pos; }
    public void           setPosition(Position p) { pos = p; }

    public BufferedImage  sprite()     {
        if (sprite == null) sprite = ResourceLoader.get(SPRITE);
        return sprite;
    }

    public int health()    { return health; }
    public int gold()      { return gold; }

    
    public int armorValue() {
        return equippedArmor == null ? 0 : 100;
    }

    public List<Item> inventory() { return inventory; }
    public Weapon     weapon()    { return equippedWeapon; }
    public Armor      armor()     { return equippedArmor; }

    
    private Object readResolve() {
        sprite = ResourceLoader.get(SPRITE);
        return this;
    }
}
